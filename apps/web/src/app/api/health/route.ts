import { NextResponse } from "next/server";

/**
 * Lightweight Next.js health check (no backend dependency).
 */
export async function GET() {
  return NextResponse.json({ status: "ok", scope: "next" });
}
