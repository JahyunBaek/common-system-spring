package com.example.commonsystem.bbs.model;

public class BoardRecord {
    private long boardId;
    private String boardCode;
    private String boardName;
    private String description;
    private Long menuId;
    private boolean useYn;

    public BoardRecord() {}

    public BoardRecord(long boardId, String boardCode, String boardName, String description, Long menuId, boolean useYn) {
        this.boardId = boardId;
        this.boardCode = boardCode;
        this.boardName = boardName;
        this.description = description;
        this.menuId = menuId;
        this.useYn = useYn;
    }

    public long getBoardId() { return boardId; }
    public void setBoardId(long boardId) { this.boardId = boardId; }

    public String getBoardCode() { return boardCode; }
    public void setBoardCode(String boardCode) { this.boardCode = boardCode; }

    public String getBoardName() { return boardName; }
    public void setBoardName(String boardName) { this.boardName = boardName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getMenuId() { return menuId; }
    public void setMenuId(Long menuId) { this.menuId = menuId; }

    public boolean isUseYn() { return useYn; }
    public void setUseYn(boolean useYn) { this.useYn = useYn; }
}
