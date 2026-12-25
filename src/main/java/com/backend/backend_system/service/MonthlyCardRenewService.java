package com.backend.backend_system.service;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.entity.MonthlyCard;
import com.backend.backend_system.entity.MonthlyCardRenewRecord;
import com.backend.backend_system.mapper.MonthlyCardMapper;
import com.backend.backend_system.mapper.MonthlyCardRenewRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 月租卡续费：按卡类型延长一个周期（月卡 +1 月，年卡 +1 年），
 * 每次续费写入续费记录；card_id + period_start 唯一，天然防止重复续费。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MonthlyCardRenewService {

    /** 到期前多少天触发自动续费 */
    @Value("${monthly.renew.ahead-days:3}")
    private int aheadDays;

    /** 自动续费扣费渠道（接入支付网关后由网关回执替换） */
    @Value("${monthly.renew.channel:WECHAT}")
    private String renewChannel;

    private final MonthlyCardMapper monthlyCardMapper;
    private final MonthlyCardRenewRecordMapper renewRecordMapper;

    /** 服务停机等原因错过续费窗口时，允许在到期后 7 天内补续 */
    private static final int AUTO_RENEW_GRACE_DAYS = 7;

    /** 需要自动续费的月卡：已开启自动续费且进入提前续费窗口 */
    public List<MonthlyCard> dueCards() {
        LocalDateTime now = LocalDateTime.now();
        return monthlyCardMapper.selectAutoRenewDue(now.minusDays(AUTO_RENEW_GRACE_DAYS),
                now.plusDays(aheadDays));
    }

    /**
     * 续费一次。source：AUTO自动续费 / MANUAL后台人工续费 / APP车主自助续费。
     * 已退订的月卡不允许续费；已过期的月卡从当前时间重新起算并恢复生效。
     */
    @Transactional
    public MonthlyCardRenewRecord renew(Long cardId, String source) {
        MonthlyCard card = monthlyCardMapper.findById(cardId);
        if (card == null) {
            throw new BusinessException("月租卡不存在");
        }
        if ("CANCELLED".equals(card.getStatus())) {
            throw new BusinessException("月卡已退订，不能续费");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oldEnd = card.getEndTime();
        LocalDateTime periodStart = oldEnd == null || oldEnd.isBefore(now) ? now : oldEnd;
        LocalDateTime periodEnd = "YEAR".equals(card.getCardType())
                ? periodStart.plusYears(1)
                : periodStart.plusMonths(1);

        MonthlyCardRenewRecord record = new MonthlyCardRenewRecord();
        record.setCardId(cardId);
        record.setPlateNo(card.getPlateNo());
        record.setAmount(card.getPrice() == null ? BigDecimal.ZERO : card.getPrice());
        record.setPeriodStart(periodStart);
        record.setPeriodEnd(periodEnd);
        record.setSource(source);
        record.setStatus("SUCCESS");
        record.setPayChannel("MANUAL".equals(source) ? "MANUAL" : renewChannel);
        record.setRemark(switch (source) {
            case "MANUAL" -> "后台人工续费";
            case "APP" -> "App 车主自助续费";
            default -> "自动续费扣费";
        });
        try {
            renewRecordMapper.insert(record);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("该周期已续费，请勿重复操作");
        }
        if (monthlyCardMapper.extendEndTime(cardId, oldEnd, periodEnd) == 0) {
            throw new BusinessException("月卡期限已变化，请刷新后重试");
        }
        log.info("月卡续费成功 cardId={} plate={} {} -> {} 来源={}",
                cardId, card.getPlateNo(), periodStart, periodEnd, source);
        return record;
    }

    /** 自动续费失败时单独开事务落一条失败记录，便于后台排查与重试 */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(Long cardId, String message) {
        MonthlyCard card = monthlyCardMapper.findById(cardId);
        if (card == null) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime periodStart = card.getEndTime() == null || card.getEndTime().isBefore(now)
                ? now : card.getEndTime();
        if (renewRecordMapper.countByPeriod(cardId, periodStart, "FAILED") > 0) {
            // 同一周期已记录过失败原因，避免每轮扫描重复写入
            return;
        }
        MonthlyCardRenewRecord record = new MonthlyCardRenewRecord();
        record.setCardId(cardId);
        record.setPlateNo(card.getPlateNo());
        record.setAmount(card.getPrice() == null ? BigDecimal.ZERO : card.getPrice());
        record.setPeriodStart(periodStart);
        record.setPeriodEnd("YEAR".equals(card.getCardType())
                ? periodStart.plusYears(1) : periodStart.plusMonths(1));
        record.setSource("AUTO");
        record.setStatus("FAILED");
        record.setRemark(truncate(message == null ? "自动续费失败" : message));
        try {
            renewRecordMapper.insert(record);
        } catch (DuplicateKeyException ignored) {
            // 同周期已有记录，失败原因不再重复写入
        }
    }

    public PageResult<MonthlyCardRenewRecord> page(String plateNo, String status, PageQuery pageQuery) {
        return PageResult.of(renewRecordMapper.count(plateNo, status),
                renewRecordMapper.selectPage(plateNo, status, pageQuery.getOffset(), pageQuery.getLimit()));
    }

    private String truncate(String value) {
        return value.length() <= 200 ? value : value.substring(0, 200);
    }
}
