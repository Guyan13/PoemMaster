package com.poemaster.dto.admin;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class SeedResult {

    private int totalGenerated;
    private int totalSkipped;
    private int totalFailed;
    private List<LevelTypeResult> details = new ArrayList<>();

    public void addDetail(LevelTypeResult detail) {
        details.add(detail);
        totalGenerated += detail.getGenerated();
        totalSkipped += detail.getSkipped();
        if (!detail.isSuccess()) {
            totalFailed++;
        }
    }

    @Data
    public static class LevelTypeResult {
        private String levelType;
        private int level;
        private String questionType;
        private int generated;
        private int skipped;
        private boolean success;
        private String error;

        public static LevelTypeResult success(String levelType, int level, String questionType,
                                               int generated, int skipped) {
            LevelTypeResult r = new LevelTypeResult();
            r.levelType = levelType;
            r.level = level;
            r.questionType = questionType;
            r.generated = generated;
            r.skipped = skipped;
            r.success = true;
            return r;
        }

        public static LevelTypeResult failure(String levelType, int level, String questionType, String error) {
            LevelTypeResult r = new LevelTypeResult();
            r.levelType = levelType;
            r.level = level;
            r.questionType = questionType;
            r.success = false;
            r.error = error;
            return r;
        }
    }

    @Data
    public static class SeedStatusResponse {
        private List<SeedStatusItem> professional = new ArrayList<>();
        private List<SeedStatusItem> international = new ArrayList<>();
    }

    @Data
    public static class SeedStatusItem {
        private int level;
        private String questionType;
        private long count;

        public static SeedStatusItem of(int level, String questionType, long count) {
            SeedStatusItem item = new SeedStatusItem();
            item.level = level;
            item.questionType = questionType;
            item.count = count;
            return item;
        }
    }
}
