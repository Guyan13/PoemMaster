package com.poemaster.benchmark;

import com.poemaster.dto.level.LeaderboardEntryResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 排行榜查询基准测试。
 *
 * <p>测试热点：
 * <ul>
 *   <li>排行榜 DTO 列表序列化（Redis 缓存写入模拟）</li>
 *   <li>排行榜 DTO 列表反序列化（Redis 缓存读取模拟）</li>
 *   <li>排行榜 Top N 排序构建</li>
 * </ul>
 *
 * <p>运行方式：
 * <pre>mvn -f backend/pom.xml test-compile exec:java -Dexec.mainClass="com.poemaster.benchmark.LeaderboardBenchmark"</pre>
 * 或直接运行 JMH 主类（需单独打包）。
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MILLISECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(1)
public class LeaderboardBenchmark {

    private ObjectMapper objectMapper;
    private List<LeaderboardEntryResponse> entries;
    private String json;

    @Setup
    public void setup() throws Exception {
        objectMapper = new ObjectMapper();
        entries = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            LeaderboardEntryResponse e = new LeaderboardEntryResponse();
            e.setRank(i);
            e.setUserId((long) i);
            e.setNickname("user_" + i);
            e.setAvatarUrl("https://example.com/avatar/" + i + ".png");
            e.setLevel(i % 10 + 1);
            entries.add(e);
        }
        json = objectMapper.writeValueAsString(entries);
    }

    @Benchmark
    public void serializeLeaderboard(Blackhole bh) throws Exception {
        String result = objectMapper.writeValueAsString(entries);
        bh.consume(result);
    }

    @Benchmark
    public void deserializeLeaderboard(Blackhole bh) throws Exception {
        List<?> result = objectMapper.readValue(json,
                objectMapper.getTypeFactory().constructCollectionType(List.class, LeaderboardEntryResponse.class));
        bh.consume(result);
    }

    @Benchmark
    public void buildTopN(Blackhole bh) {
        List<LeaderboardEntryResponse> top50 = new ArrayList<>();
        for (int i = 0; i < 50 && i < entries.size(); i++) {
            top50.add(entries.get(i));
        }
        bh.consume(top50);
    }
}
