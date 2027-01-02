import { CircleAlert, CircleCheck, Info, TriangleAlert } from "lucide-react";
import type { ComponentProps, ReactNode } from "react";

const tones = {
  success: { Icon: CircleCheck, style: "bg-mint text-primary-strong" },
  info: { Icon: Info, style: "bg-info-soft text-info" },
  warning: { Icon: TriangleAlert, style: "bg-warning-soft text-warning" },
  error: { Icon: CircleAlert, style: "bg-danger-soft text-danger" },
};

type NoticeProps = {
  tone: keyof typeof tones;
  title: string;
  children: ReactNode;
  role?: "status" | "alert";
};

export function Notice({ tone, title, role, children }: NoticeProps) {
  const { Icon, style } = tones[tone];
  return (
    <div role={role} className={`flex flex-wrap items-start gap-3 rounded-control p-[min(1rem,16px)] ${style}`}>
      <Icon aria-hidden className="mt-0.5 size-5 shrink-0" />
      <div className="min-w-0 flex-[1_1_10rem]">
        <strong className="font-semibold">{title}</strong>
        <div className="text-sm leading-6 text-ink">{children}</div>
      </div>
    </div>
  );
}

export function Panel({ className = "", ...props }: ComponentProps<"section">) {
  return <section className={`min-w-0 rounded-panel border border-line bg-surface p-inset shadow-panel sm:p-6 ${className}`} {...props} />;
}
