package com.poemaster.scheduler;

import com.poemaster.entity.contest.Contest;
import com.poemaster.entity.contest.ContestStageLog;
import com.poemaster.service.contest.ContestPromotionService;
import com.poemaster.service.contest.ContestResultService;
import com.poemaster.service.contest.ContestService;
import com.poemaster.service.notification.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 赛事阶段推进定时器。
 *
 * <p>每 5 分钟扫描一次未结束赛事，根据时间阈值自动推进阶段。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ContestScheduler {

    private final ContestPromotionService promotionService;
    private final ContestResultService resultService;
    private final ContestService contestService;
    private final NotificationService notificationService;

    /**
     * 每 5 分钟扫描赛事阶段。
     */
    @Scheduled(fixedRate = 300_000)
    public void scanContestStages() {
        log.debug("开始扫描赛事阶段...");
        List<Contest> contests = contestService.findActiveContests();

        LocalDateTime now = LocalDateTime.now();
        for (Contest contest : contests) {
            try {
                processContest(contest, now);
            } catch (Exception e) {
                log.error("赛事阶段推进失败: contestId={}", contest.getId(), e);
            }
        }
    }

    private void processContest(Contest contest, LocalDateTime now) {
        String stage = contest.getStage();
        if (stage == null) {
            stage = "draft";
        }

        switch (stage) {
            case "registration" -> maybeTransitionToPreliminary(contest, now);
            case "preliminary" -> maybeTransitionToSemifinal(contest, now);
            case "semifinal" -> maybeTransitionToFinal(contest, now);
            case "final" -> maybeTransitionToEnded(contest, now);
            default -> log.debug("赛事无需推进: contestId={}, stage={}", contest.getId(), stage);
        }
    }

    private void maybeTransitionToPreliminary(Contest contest, LocalDateTime now) {
        if (contest.getRegistrationEnd() != null && now.isAfter(contest.getRegistrationEnd())) {
            transition(contest, "preliminary",
                    "报名结束，自动进入海选期");
        }
    }

    private void maybeTransitionToSemifinal(Contest contest, LocalDateTime now) {
        if (contest.getSemifinalStart() != null && now.isAfter(contest.getSemifinalStart())) {
            List<Long> promoted = promotionService.promoteFromPreliminary(contest.getId(), 32);
            String reason = "海选结束，晋级 " + promoted.size() + " 人进入半决赛";
            transition(contest, "semifinal", reason);
            notifyPromotedUsers(contest, promoted, "恭喜您晋级半决赛");
        }
    }

    private void maybeTransitionToFinal(Contest contest, LocalDateTime now) {
        if (contest.getFinalStart() != null && now.isAfter(contest.getFinalStart())) {
            List<Long> promoted = promotionService.promoteFromSemifinal(contest.getId(), 8);
            String reason = "半决赛结束，晋级 " + promoted.size() + " 人进入总决赛";
            transition(contest, "final", reason);
            notifyPromotedUsers(contest, promoted, "恭喜您晋级总决赛");
        }
    }

    private void maybeTransitionToEnded(Contest contest, LocalDateTime now) {
        if (contest.getFinalEnd() != null && now.isAfter(contest.getFinalEnd())) {
            var rankings = contestService.getRanking(contest.getId());
            if (rankings != null && !rankings.isEmpty()) {
                resultService.archiveFinalResult(contest.getId(),
                        rankings.subList(0, Math.min(3, rankings.size())));
                resultService.distributeRewards(contest.getId(), rankings);
            }
            transition(contest, "ended", "总决赛结束，赛事完结");
        }
    }

    private void transition(Contest contest, String newStage, String reason) {
        String oldStage = contest.getStage();
        boolean updated = contestService.updateStage(contest.getId(), oldStage, newStage);

        if (updated) {
            ContestStageLog logEntry = new ContestStageLog();
            logEntry.setContestId(contest.getId());
            logEntry.setOldStage(oldStage);
            logEntry.setNewStage(newStage);
            logEntry.setTriggeredBy("scheduler");
            logEntry.setReason(reason);
            contestService.saveStageLog(logEntry);

            log.info("赛事阶段推进: contestId={}, {} -> {}, reason={}",
                    contest.getId(), oldStage, newStage, reason);
        }
    }

    @Async("notificationExecutor")
    public void notifyPromotedUsers(Contest contest, List<Long> userIds, String title) {
        for (Long userId : userIds) {
            try {
                notificationService.sendNotification(
                        userId,
                        "contest",
                        title,
                        "赛事: " + contest.getName(),
                        "contest",
                        contest.getId());
            } catch (Exception e) {
                log.warn("晋级通知发送失败: userId={}", userId, e);
            }
        }
    }
}
