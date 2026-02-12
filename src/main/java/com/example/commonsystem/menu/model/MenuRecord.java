package com.example.commonsystem.menu.model;

public class MenuRecord {
    private long menuId;
    private Long parentMenuId;
    private String menuName;
    private String path;
    private String icon;
    private int sortOrder;
    private boolean useYn;
    private boolean adminMenu;

    public MenuRecord() {}

    public MenuRecord(long menuId, Long parentMenuId, String menuName, String path, String icon, int sortOrder, boolean useYn, boolean adminMenu) {
        this.menuId = menuId;
        this.parentMenuId = parentMenuId;
        this.menuName = menuName;
        this.path = path;
        this.icon = icon;
        this.sortOrder = sortOrder;
        this.useYn = useYn;
        this.adminMenu = adminMenu;
    }

    public long getMenuId() { return menuId; }
    public void setMenuId(long menuId) { this.menuId = menuId; }

    public Long getParentMenuId() { return parentMenuId; }
    public void setParentMenuId(Long parentMenuId) { this.parentMenuId = parentMenuId; }

    public String getMenuName() { return menuName; }
    public void setMenuName(String menuName) { this.menuName = menuName; }

    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }

    public boolean isUseYn() { return useYn; }
    public void setUseYn(boolean useYn) { this.useYn = useYn; }

    public boolean isAdminMenu() { return adminMenu; }
    public void setAdminMenu(boolean adminMenu) { this.adminMenu = adminMenu; }
}
