interface Props {
  message: string;
}

export default function ErrorBanner({ message }: Props) {
  return (
    <div className="rounded-lg border border-red-200 dark:border-red-900 bg-red-50 dark:bg-red-950/40 px-5 py-4 flex items-start gap-3">
      <svg
        className="w-4 h-4 text-red-500 flex-shrink-0 mt-0.5"
        viewBox="0 0 16 16"
        fill="none"
        aria-hidden="true"
      >
        <path
          d="M8 1.5L14.5 13H1.5L8 1.5Z"
          stroke="currentColor"
          strokeWidth="1.25"
          strokeLinecap="round"
          strokeLinejoin="round"
        />
        <path
          d="M8 6.5v3M8 11.5v.5"
          stroke="currentColor"
          strokeWidth="1.25"
          strokeLinecap="round"
        />
      </svg>
      <p className="text-sm text-red-700 dark:text-red-400 leading-relaxed">{message}</p>
    </div>
  );
}
