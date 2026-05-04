import { cn } from "@/lib/utils";
import type { WizardStep } from "../types";

const STEPS: { step: WizardStep; label: string }[] = [
  { step: 1, label: "Upload" },
  { step: 2, label: "Configure" },
  { step: 3, label: "Generate" },
  { step: 4, label: "Preview" },
];

export function StepIndicator({ currentStep }: { currentStep: WizardStep }) {
  return (
    <nav aria-label="Progress" className="mb-8">
      <ol className="flex flex-wrap items-center gap-2 sm:gap-4">
        {STEPS.map(({ step, label }, i) => {
          const done = currentStep > step;
          const active = currentStep === step;
          return (
            <li key={step} className="flex items-center gap-2 sm:gap-4">
              <div className="flex items-center gap-2">
                <span
                  className={cn(
                    "flex size-8 shrink-0 items-center justify-center rounded-full border text-sm font-medium",
                    done && "border-primary bg-primary text-primary-foreground",
                    active &&
                      !done &&
                      "border-primary bg-primary/10 text-primary",
                    !done && !active && "border-muted text-muted-foreground"
                  )}
                >
                  {done ? "✓" : step}
                </span>
                <span
                  className={cn(
                    "hidden text-sm font-medium sm:inline",
                    active && "text-foreground",
                    !active && "text-muted-foreground"
                  )}
                >
                  {label}
                </span>
              </div>
              {i < STEPS.length - 1 ? (
                <span
                  className="hidden h-px w-6 bg-border sm:block sm:w-10"
                  aria-hidden
                />
              ) : null}
            </li>
          );
        })}
      </ol>
    </nav>
  );
}
