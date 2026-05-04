"use client";

import { useQuery } from "@tanstack/react-query";
import { apiClient } from "@/lib/api-client";
import { Badge } from "@/components/ui/badge";
import { cn } from "@/lib/utils";

type HealthPayload = {
  status: string;
  version?: string;
};

export function BackendStatus({ className }: { className?: string }) {
  const { data, isError, isFetching } = useQuery({
    queryKey: ["backend-health"],
    queryFn: async () => {
      const { data: body } = await apiClient.get<HealthPayload>("/health");
      return body;
    },
    refetchInterval: 60_000,
    retry: 2,
  });

  const ok = !isError && data?.status === "ok";

  return (
    <div
      className={cn(
        "flex flex-wrap items-center gap-2 text-sm text-muted-foreground",
        className
      )}
    >
      <span>API:</span>
      <Badge variant={ok ? "default" : "destructive"}>
        {isFetching && !data ? "Checking…" : ok ? "Connected" : "Unavailable"}
      </Badge>
      {data?.version ? (
        <span className="text-xs">v{data.version}</span>
      ) : null}
    </div>
  );
}
