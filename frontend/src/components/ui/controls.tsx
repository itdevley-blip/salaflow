import { ChevronDown, CircleAlert, LoaderCircle } from "lucide-react";
import { useId, type ComponentProps, type ReactNode } from "react";

const variants = {
  primary: "bg-primary text-surface enabled:hover:bg-primary-strong",
  secondary: "border border-primary bg-surface text-primary enabled:hover:bg-mint",
  accent: "bg-accent text-ink enabled:hover:bg-accent-strong",
  danger: "bg-danger text-surface enabled:hover:bg-danger-strong",
};

type ButtonProps = ComponentProps<"button"> & {
  variant?: keyof typeof variants;
  loading?: boolean;
  icon?: ReactNode;
};

export function Button({
  variant = "primary", loading = false, disabled, type = "button", icon,
  className = "", children, ...props
}: ButtonProps) {
  const style = loading ? "bg-mint text-primary-strong"
    : disabled ? "bg-inactive text-muted" : variants[variant];
  return (
    <button {...props} type={type} disabled={disabled || loading} aria-busy={loading}
      className={`inline-flex min-h-control items-center justify-center gap-2 rounded-control px-[min(1rem,4vw)] py-2 font-semibold motion-safe:transition-colors disabled:cursor-not-allowed [&_svg]:size-5 ${style} ${className}`}>
      {loading ? <LoaderCircle aria-hidden className="motion-safe:animate-spin motion-safe:[animation-iteration-count:3]" />
        : icon && <span aria-hidden>{icon}</span>}
      {children}
    </button>
  );
}

export function TextLink({ className = "", ...props }: ComponentProps<"a">) {
  return <a className={`inline-flex min-h-11 items-center gap-2 font-semibold text-primary underline-offset-4 hover:underline ${className}`} {...props} />;
}

type LabelProps = { label: string; hint?: string; error?: string };
type SelectProps = { as: "select" } & ComponentProps<"select">;

function Select({ as: Tag, ...props }: SelectProps) {
  return <Tag {...props} />;
}

type FieldProps = LabelProps & (
  | ({ as?: never } & ComponentProps<"input">)
  | SelectProps
);

export function Field({ label, hint, error, id, className = "", ...props }: FieldProps) {
  const generated = useId();
  const fieldId = id ?? generated;
  const message = error || hint;
  const attributes = {
    id: fieldId,
    "aria-invalid": Boolean(error),
    "aria-describedby": [props["aria-describedby"], message && `${fieldId}-note`].filter(Boolean).join(" ") || undefined,
    className: `min-h-control w-full rounded-control border bg-surface px-[min(0.875rem,4vw)] py-2 disabled:bg-inactive ${error ? "border-danger" : "border-control"} ${props.as === "select" ? "appearance-none pr-[min(2.75rem,44px)]" : ""} ${className}`,
  };
  return (
    <div className="min-w-0">
      <label className="mb-1.5 block font-medium" htmlFor={fieldId}>{label}</label>
      <div className="relative">
        {props.as === "select" ? (
          <>
            <Select {...props} {...attributes} />
            <ChevronDown aria-hidden className="pointer-events-none absolute top-1/2 right-3 size-[min(1.25rem,20px)] -translate-y-1/2 text-muted" />
          </>
        ) : <input {...props} {...attributes} />}
      </div>
      {message && (
        <p id={`${fieldId}-note`} className={`mt-1 flex items-start gap-1.5 text-sm leading-6 ${error ? "text-danger" : "text-muted"}`}>
          {error && <CircleAlert aria-hidden className="mt-1 size-4 shrink-0" />}
          {message}
        </p>
      )}
    </div>
  );
}
