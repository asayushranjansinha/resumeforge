import { Loader2Icon } from "lucide-react";
import { cn } from "@/lib/utils";

export function PageLoader({
  className,
  label = "Loading…",
}: {
  className?: string;
  label?: string;
}) {
  return (
    <div
      className={cn(
        "flex flex-col items-center justify-center gap-3 py-12 text-muted-foreground",
        className
      )}
      role="status"
      aria-live="polite"
    >
      <Loader2Icon className="size-10 animate-spin" aria-hidden />
      <span className="text-sm">{label}</span>
    </div>
  );
}
