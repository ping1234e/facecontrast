package com.cscec83.smth.facecontrast.face.xml;

import java.util.ArrayList;
import java.util.List;

/**
 * 海康人脸搜索分页处理器
 */
public class HikVisionPaginationHandler {

    private String currentSearchId;
    private int totalRecords;
    private int pageSize = 50; // 默认每页50条
    private List<MatchElement> allResults = new ArrayList<>();

    /**
     * 处理分页响应
     */
    public void processPage(FDSearchResult pageResult) {
        if (pageResult == null) return;

        // 保存搜索ID
        if (currentSearchId == null) {
            currentSearchId = pageResult.getSearchID();
            totalRecords = pageResult.getTotalMatches();
        }

        // 添加当前页结果
        if (pageResult.getMatchList() != null &&
                pageResult.getMatchList() != null) {
            allResults.addAll(pageResult.getMatchList());
        }
    }

    /**
     * 是否还有更多数据
     */
    public boolean hasMore(FDSearchResult currentPage) {
        return currentPage != null && currentPage.hasMore();
    }

    /**
     * 获取所有结果
     */
    public List<MatchElement> getAllResults() {
        return new ArrayList<>(allResults);
    }

    /**
     * 获取总页数
     */
    public int getTotalPages() {
        if (pageSize <= 0) return 0;
        return (int) Math.ceil((double) totalRecords / pageSize);
    }

    /**
     * 获取当前页码
     */
    public int getCurrentPage() {
        if (pageSize <= 0 || allResults.isEmpty()) return 1;
        return (int) Math.ceil((double) allResults.size() / pageSize);
    }
}
