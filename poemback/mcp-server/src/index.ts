#!/usr/bin/env node
import { Server } from "@modelcontextprotocol/sdk/server/index.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import { SSEServerTransport } from "@modelcontextprotocol/sdk/server/sse.js";
import { CallToolRequestSchema, ListToolsRequestSchema } from "@modelcontextprotocol/sdk/types.js";
import express from "express";

/**
 * Poemaster MCP Server
 * 双协议支持：Stdio（供本地AI代理调用）+ SSE（供远程前端AI代理调用）
 */

const server = new Server(
  {
    name: "poemaster-mcp",
    version: "1.0.0",
  },
  {
    capabilities: {
      tools: {},
    },
  }
);

// 注册工具列表
server.setRequestHandler(ListToolsRequestSchema, async () => {
  return {
    tools: [
      {
        name: "get_api_contract",
        description: "读取指定路径的接口契约",
        inputSchema: {
          type: "object",
          properties: {
            path: { type: "string", description: "API路径，如 /api/v1/users" },
          },
          required: ["path"],
        },
      },
      {
        name: "get_prd_section",
        description: "读取PRD文档的指定章节",
        inputSchema: {
          type: "object",
          properties: {
            doc: { type: "string", description: "文档名，如 01_PRD.md" },
            section: { type: "string", description: "章节标题，如 核心功能区" },
          },
          required: ["doc", "section"],
        },
      },
      {
        name: "check_architecture",
        description: "执行架构依赖规则检查（ArchUnit）",
        inputSchema: {
          type: "object",
          properties: {},
        },
      },
      {
        name: "check_alibaba_rules",
        description: "执行阿里Java规约扫描（P3C）",
        inputSchema: {
          type: "object",
          properties: {},
        },
      },
      {
        name: "query_admin_user_contract",
        description: "查询Admin用户管理模块的接口契约（用户列表、封禁、角色变更等）",
        inputSchema: {
          type: "object",
          properties: {
            action: { type: "string", description: "操作类型：list / ban / unban / updateRole" },
          },
        },
      },
      {
        name: "query_admin_post_contract",
        description: "查询Admin内容审核模块的接口契约（帖子审核、状态流转、批量操作等）",
        inputSchema: {
          type: "object",
          properties: {
            action: { type: "string", description: "操作类型：review / batchApprove / batchReject / getTimeline" },
          },
        },
      },
      {
        name: "query_admin_question_contract",
        description: "查询Admin题库管理模块的接口契约（题库CRUD、题型配置等）",
        inputSchema: {
          type: "object",
          properties: {
            action: { type: "string", description: "操作类型：create / update / delete / list / getDetail" },
          },
        },
      },
      {
        name: "query_level_question_types",
        description: "查询专业版过级题型扩展接口契约（填空、默写、赏析、创作四种题型评分与提交）",
        inputSchema: {
          type: "object",
          properties: {
            type: { type: "string", description: "题型：FILL_BLANK / RECITE / APPRECIATION / CREATION" },
          },
        },
      },
      {
        name: "get_level_strategy",
        description: "查询组卷策略规则（专业版/留学生版各等级题型配比与通过标准）",
        inputSchema: {
          type: "object",
          properties: {
            levelType: { type: "string", description: "版本：professional / international" },
            level: { type: "number", description: "等级 1-10" },
          },
        },
      },
      {
        name: "get_daily_recommend",
        description: "查询每日推荐接口契约与数据结构",
        inputSchema: {
          type: "object",
          properties: {
            date: { type: "string", description: "日期，如 2026-06-10" },
          },
        },
      },
      {
        name: "get_banner_list",
        description: "查询 Banner/活动配置接口契约",
        inputSchema: {
          type: "object",
          properties: {
            position: { type: "string", description: "位置：home / profile / activity" },
          },
        },
      },
      {
        name: "get_free_ticket_contract",
        description: "查询免票专栏接口契约（景点列表、详情、任务挑战、领取）",
        inputSchema: {
          type: "object",
          properties: {},
        },
      },
      {
        name: "get_performance_baseline",
        description: "查询性能基线与可观测性指标接口契约（Actuator、Prometheus、JMH）",
        inputSchema: {
          type: "object",
          properties: {
            type: { type: "string", description: "类型：actuator / prometheus / jmh / cache" },
          },
        },
      },
    ],
  };
});

// 注册工具调用处理器
server.setRequestHandler(CallToolRequestSchema, async (request) => {
  const { name, arguments: args } = request.params;

  switch (name) {
    case "get_api_contract": {
      const path = (args as any).path;
      return {
        content: [
          {
            type: "text",
            text: `[API契约] ${path}\n请查阅 docs/04_API.md 获取完整接口定义。`,
          },
        ],
      };
    }
    case "get_prd_section": {
      const doc = (args as any).doc;
      const section = (args as any).section;
      return {
        content: [
          {
            type: "text",
            text: `[PRD章节] ${doc} - ${section}\n请查阅 docs/${doc} 获取完整需求定义。`,
          },
        ],
      };
    }
    case "check_architecture": {
      return {
        content: [
          {
            type: "text",
            text: `[架构检查] 请在后端目录执行：mvn test -Dtest=*DependencyRulesTest`,
          },
        ],
      };
    }
    case "check_alibaba_rules": {
      return {
        content: [
          {
            type: "text",
            text: `[规约扫描] 请在后端目录执行：mvn p3c:p3c`,
          },
        ],
      };
    }
    case "query_admin_user_contract": {
      const action = (args as any).action || "list";
      return {
        content: [
          {
            type: "text",
            text: `[Admin用户管理接口] action=${action}\n请查阅 docs/04_API.md 中 /api/v1/admin/users 相关定义。`,
          },
        ],
      };
    }
    case "query_admin_post_contract": {
      const action = (args as any).action || "review";
      return {
        content: [
          {
            type: "text",
            text: `[Admin内容审核接口] action=${action}\n请查阅 docs/04_API.md 中 /api/v1/admin/posts 相关定义。`,
          },
        ],
      };
    }
    case "query_admin_question_contract": {
      const action = (args as any).action || "list";
      return {
        content: [
          {
            type: "text",
            text: `[Admin题库管理接口] action=${action}\n请查阅 docs/04_API.md 中 /api/v1/admin/questions 相关定义。`,
          },
        ],
      };
    }
    case "query_level_question_types": {
      const qType = (args as any).type || "ALL";
      return {
        content: [
          {
            type: "text",
            text: `[专业版过级题型接口] type=${qType}\n支持 FILL_BLANK / RECITE / APPRECIATION / CREATION 四种题型。\n请查阅 docs/04_API.md 中 /api/v1/level/questions 相关定义。`,
          },
        ],
      };
    }
    case "get_level_strategy": {
      const stLevelType = (args as any).levelType || "professional";
      const stLevel = (args as any).level || 1;
      const passRate = stLevelType === "international" ? "70%" : "85%";
      let ratio = "";
      if (stLevelType === "professional") {
        if (stLevel <= 3) {
          ratio = "填空 40% / 默写 40% / 赏析 20%";
        } else if (stLevel <= 7) {
          ratio = "填空 25% / 默写 25% / 赏析 30% / 创作 20%";
        } else {
          ratio = "填空 20% / 默写 20% / 赏析 30% / 创作 30%";
        }
      } else {
        if (stLevel <= 3) {
          ratio = "选择 50% / 连线 30% / 拼音 20%";
        } else if (stLevel <= 7) {
          ratio = "选择 30% / 连线 25% / 拼音 25% / 翻译 20%";
        } else {
          ratio = "选择 25% / 连线 25% / 拼音 25% / 翻译 25%";
        }
      }
      return {
        content: [
          {
            type: "text",
            text: `[组卷策略] ${stLevelType} L${stLevel}\n通过标准：${passRate}\n题型配比：${ratio}\n每级 10 题，每题 10 分。`,
          },
        ],
      };
    }
    case "get_daily_recommend": {
      const recDate = (args as any).date || "today";
      return {
        content: [
          {
            type: "text",
            text: `[每日推荐接口] date=${recDate}\nGET /api/v1/recommends/daily?date=YYYY-MM-DD\n返回：poetryId, recommendType(solar_term/hot/history_today), title, description, coverUrl\n请查阅 docs/04_API.md 获取完整定义。`,
          },
        ],
      };
    }
    case "get_banner_list": {
      const bannerPos = (args as any).position || "all";
      return {
        content: [
          {
            type: "text",
            text: `[Banner接口] position=${bannerPos}\nGET /api/v1/banners?position=home|profile|activity\n返回：id, title, imageUrl, linkUrl, position, sortOrder\n请查阅 docs/04_API.md 获取完整定义。`,
          },
        ],
      };
    }
    case "get_free_ticket_contract": {
      return {
        content: [
          {
            type: "text",
            text: `[免票专栏接口]\nGET /api/v1/map/free-tickets?cityName=xxx&page=1&size=20\nGET /api/v1/map/free-tickets/{spotId}\nPOST /api/v1/map/free-tickets/{spotId}/claim\n请查阅 docs/04_API.md 获取完整定义。`,
          },
        ],
      };
    }
    case "get_performance_baseline": {
      const perfType = (args as any).type || "all";
      let text = "[性能基线与可观测性]\n";
      if (perfType === "all" || perfType === "actuator") {
        text += "Actuator 端点：/actuator/health | /actuator/info | /actuator/metrics | /actuator/prometheus\n";
      }
      if (perfType === "all" || perfType === "prometheus") {
        text += "Prometheus 指标：cache_hit_total, cache_miss_total, cache_penetration_blocked_total, cache_access_seconds\n";
      }
      if (perfType === "all" || perfType === "jmh") {
        text += "JMH 基准测试：LeaderboardBenchmark（序列化/反序列化/TopN构建）\n运行：mvn -f backend/pom.xml test-compile exec:java -Dexec.mainClass=com.poemaster.benchmark.LeaderboardBenchmark\n";
      }
      if (perfType === "all" || perfType === "cache") {
        text += "缓存策略：Spring Cache + RedisCacheManager，差异化 TTL（user:30min, poetry:24h, ranking:5min）\n穿透防护：空值占位符 __NULL__ + 短 TTL 回写\n";
      }
      return {
        content: [{ type: "text", text }],
      };
    }
    default:
      throw new Error(`未知工具: ${name}`);
  }
});

// 启动方式判断：Stdio vs SSE
const transportType = process.argv.includes("--sse") ? "sse" : "stdio";

if (transportType === "stdio") {
  const transport = new StdioServerTransport();
  await server.connect(transport);
  console.error("[MCP] Stdio transport started");
} else {
  const app = express();
  const PORT = parseInt(process.env.MCP_PORT || "3001");

  app.get("/sse", async (req, res) => {
    const transport = new SSEServerTransport("/messages", res);
    await server.connect(transport);
  });

  app.post("/messages", async (req, res) => {
    // SSE transport handles message posting internally
    res.status(200).end();
  });

  app.listen(PORT, "0.0.0.0", () => {
    console.log(`[MCP] SSE transport started at http://0.0.0.0:${PORT}/sse`);
  });
}
