package com.backend.backend_system.service;

import com.backend.backend_system.common.exception.BusinessException;
import com.backend.backend_system.dto.MenuVO;
import com.backend.backend_system.entity.SysMenu;
import com.backend.backend_system.mapper.SysMenuMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SysMenuService {

    private final SysMenuMapper menuMapper;

    public List<SysMenu> listAll() {
        return menuMapper.selectAll();
    }

    public SysMenu getById(Long id) {
        return menuMapper.findById(id);
    }

    public void create(SysMenu menu) {
        menuMapper.insert(menu);
    }

    public void update(SysMenu menu) {
        menuMapper.update(menu);
    }

    public void delete(Long id) {
        if (menuMapper.countChildren(id) > 0) {
            throw new BusinessException("存在下级菜单，无法删除");
        }
        menuMapper.deleteById(id);
    }

    /**
     * 构建菜单树
     */
    public List<MenuVO> buildTree(List<SysMenu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, MenuVO> voMap = menus.stream().collect(Collectors.toMap(SysMenu::getId, m -> {
            MenuVO vo = new MenuVO();
            vo.setId(m.getId());
            vo.setParentId(m.getParentId());
            vo.setMenuName(m.getMenuName());
            vo.setMenuType(m.getMenuType());
            vo.setPath(m.getPath());
            vo.setComponent(m.getComponent());
            vo.setPerms(m.getPerms());
            vo.setIcon(m.getIcon());
            vo.setSort(m.getSort());
            vo.setVisible(m.getVisible());
            vo.setStatus(m.getStatus());
            return vo;
        }));

        List<MenuVO> roots = new ArrayList<>();
        for (SysMenu menu : menus) {
            MenuVO vo = voMap.get(menu.getId());
            if (menu.getParentId() == null || menu.getParentId() == 0 || !voMap.containsKey(menu.getParentId())) {
                roots.add(vo);
            } else {
                voMap.get(menu.getParentId()).getChildren().add(vo);
            }
        }
        roots.sort((a, b) -> Integer.compare(a.getSort() == null ? 0 : a.getSort(), b.getSort() == null ? 0 : b.getSort()));
        return roots;
    }
}
