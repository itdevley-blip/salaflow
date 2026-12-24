export default function Home() {
  return (
    <main className="grid min-h-dvh place-items-center bg-linear-to-b from-teal-50 to-white px-6 py-12 text-center text-slate-900">
      <div>
        <svg aria-hidden="true" viewBox="0 0 100 80" className="mx-auto mb-5 w-24">
          <circle cx="50" cy="24" r="19" fill="#fbbf24" />
          <path d="M8 25q26 0 42 18 16-18 42-18v32q-26 0-42 16Q34 57 8 57Z" fill="#0f766e" />
          <path d="M8 25q26 0 42 18v30Q34 57 8 57Z" fill="#14b8a6" />
          <path d="M50 43v30" stroke="white" strokeWidth="4" />
        </svg>
        <h1 lang="en" className="text-5xl font-bold tracking-tight sm:text-6xl">
          Sala<span className="text-teal-700">Flow</span>
        </h1>
        <p className="mt-6 text-lg leading-loose text-slate-700">
          គេហទំព័រកំពុងសាងសង់
        </p>
        <p lang="en" className="text-sm text-slate-600">
          Site under development
        </p>
      </div>
    </main>
  );
}
