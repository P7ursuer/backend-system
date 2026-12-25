package com.backend.backend_system.controller;

import com.backend.backend_system.common.PageQuery;
import com.backend.backend_system.common.result.PageResult;
import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.entity.MonthlyCard;
import com.backend.backend_system.entity.MonthlyCardReminder;
import com.backend.backend_system.entity.MonthlyCardRenewRecord;
import com.backend.backend_system.service.MonthlyCardMaintenanceService;
import com.backend.backend_system.service.MonthlyCardReminderService;
import com.backend.backend_system.service.MonthlyCardRenewService;
import com.backend.backend_system.service.MonthlyCardService;
import com.backend.backend_system.common.annotation.OperLog;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
@OperLog(title = "月租卡管理")
@RestController
@RequestMapping("/api/monthly-card")
@RequiredArgsConstructor
public class MonthlyCardController {

    private final MonthlyCardService monthlyCardService;
    private final MonthlyCardRenewService renewService;
    private final MonthlyCardReminderService reminderService;
    private final MonthlyCardMaintenanceService maintenanceService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('monthlyCard:list')")
    public Result<PageResult<MonthlyCard>> list(@RequestParam(required = false) String plateNo,
                                                @RequestParam(required = false) String status,
                                                PageQuery pageQuery) {
        return Result.ok(monthlyCardService.page(plateNo, status, pageQuery));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('monthlyCard:list')")
    public Result<MonthlyCard> get(@PathVariable Long id) {
        return Result.ok(monthlyCardService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('monthlyCard:add')")
    public Result<Void> create(@RequestBody MonthlyCard card) {
        monthlyCardService.create(card);
        return Result.ok();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('monthlyCard:edit')")
    public Result<Void> update(@RequestBody MonthlyCard card) {
        monthlyCardService.update(card);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('monthlyCard:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        monthlyCardService.delete(id);
        return Result.ok();
    }

    // ------------------------------------------------------------ 续费与提醒

    /** 后台人工续费一个周期（月卡 +1 月，年卡 +1 年） */
    @PostMapping("/{id}/renew")
    @PreAuthorize("hasAuthority('monthlyCard:renew')")
    public Result<MonthlyCardRenewRecord> renew(@PathVariable Long id) {
        return Result.ok(renewService.renew(id, "MANUAL"));
    }

    /** 续费记录分页（支持车牌号与状态过滤） */
    @GetMapping("/renew/records")
    @PreAuthorize("hasAuthority('monthlyCard:list')")
    public Result<PageResult<MonthlyCardRenewRecord>> renewRecords(@RequestParam(required = false) String plateNo,
                                                                   @RequestParam(required = false) String status,
                                                                   PageQuery pageQuery) {
        return Result.ok(renewService.page(plateNo, status, pageQuery));
    }

    /** 立即执行一次自动续费、过期归档与到期提醒扫描 */
    @PostMapping("/renew/scan")
    @PreAuthorize("hasAuthority('monthlyCard:renew')")
    public Result<Map<String, Integer>> scan() {
        return Result.ok(maintenanceService.runScan());
    }

    /** 开启/关闭自动续费 */
    @PutMapping("/{id}/auto-renew")
    @PreAuthorize("hasAuthority('monthlyCard:edit')")
    public Result<Void> autoRenew(@PathVariable Long id, @RequestParam boolean enabled) {
        monthlyCardService.updateAutoRenew(id, enabled);
        return Result.ok();
    }

    @GetMapping("/reminders/list")
    @PreAuthorize("hasAuthority('monthlyCard:list')")
    public Result<PageResult<MonthlyCardReminder>> reminders(@RequestParam(required = false) String plateNo,
                                                             @RequestParam(required = false) String remindType,
                                                             @RequestParam(required = false) String status,
                                                             PageQuery pageQuery) {
        return Result.ok(reminderService.page(plateNo, remindType, status, pageQuery));
    }

    @GetMapping("/reminders/unread-count")
    @PreAuthorize("hasAuthority('monthlyCard:list')")
    public Result<Long> unreadReminders() {
        return Result.ok(reminderService.unreadCount());
    }

    @PutMapping("/reminders/{id}/handle")
    @PreAuthorize("hasAuthority('monthlyCard:edit')")
    public Result<Void> handleReminder(@PathVariable Long id) {
        reminderService.handle(id);
        return Result.ok();
    }
}
