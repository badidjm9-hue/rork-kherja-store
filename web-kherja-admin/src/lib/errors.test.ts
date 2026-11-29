import { describe, expect, it } from "vitest";
import { ERROR_COPY, errorKind } from "./errors";

describe("errorKind", () => {
  it("detects offline", () => {
    expect(errorKind(new TypeError("Failed to fetch"))).toBe("offline");
    expect(errorKind(new Error("anything"), false)).toBe("offline");
  });
  it("detects timeout, session, permission and server failures", () => {
    expect(errorKind(new Error("Request timed out"))).toBe("timeout");
    expect(errorKind(new Error("JWT expired"))).toBe("session");
    expect(errorKind(new Error("permission denied for table rides"))).toBe("forbidden");
    expect(errorKind(new Error("503 Service Unavailable"))).toBe("server");
  });
  it("falls back to unknown", () => {
    expect(errorKind("weird")).toBe("unknown");
  });
  it("has complete copy for every kind", () => {
    for (const copy of Object.values(ERROR_COPY)) expect(copy.every((s) => s.length > 0)).toBe(true);
  });
});
