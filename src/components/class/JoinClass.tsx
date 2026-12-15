import React, { useEffect, useState } from "react";
import { STORAGE_KEYS } from "../../storage/keys";
import { normalizeClassCode, validateClassCode } from "../../storage/packet";
import { safeStorage } from "../../storage/safeStorage";
import type { ClassRecord } from "../../types/pathway";

export interface JoinClassProps {
  joinedClass?: ClassRecord | null;
  onJoin?: (record: ClassRecord) => void;
  onLeave?: () => void;
  className?: string;
}

export const JoinClass: React.FC<JoinClassProps> = ({
  joinedClass: controlledJoinedClass,
  onJoin,
  onLeave,
  className = "",
}) => {
  const [joinedClass, setJoinedClass] = useState<ClassRecord | null>(() => {
    if (controlledJoinedClass !== undefined) {
      return controlledJoinedClass;
    }
    return safeStorage.getJson<ClassRecord | null>(
      STORAGE_KEYS.CLASS_JOINED,
      null,
    );
  });

  const [codeInput, setCodeInput] = useState<string>("");
  const [error, setError] = useState<string | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);

  useEffect(() => {
    if (controlledJoinedClass !== undefined) {
      setJoinedClass(controlledJoinedClass);
    }
  }, [controlledJoinedClass]);

  const handleCodeChange = (rawValue: string) => {
    setError(null);
    setStatusMessage(null);
    // Keep uppercase while typing; full trim + regex check happens on submit.
    setCodeInput(rawValue.toUpperCase());
  };

  const handleJoinSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);
    setStatusMessage(null);

    const trimmedNormalized = normalizeClassCode(codeInput);
    setCodeInput(trimmedNormalized);

    const validation = validateClassCode(trimmedNormalized);
    if (!validation.ok) {
      setError(validation.error);
      return;
    }

    const record: ClassRecord = {
      code: validation.code,
      name: validation.code,
      role: "student",
      createdAt: new Date().toISOString(),
    };

    const saved = safeStorage.setJson(STORAGE_KEYS.CLASS_JOINED, record);
    if (!saved) {
      setError("Could not save class on this phone. Please check storage.");
      return;
    }

    setJoinedClass(record);
    setCodeInput("");
    setStatusMessage(`You joined ${record.code}`);
    onJoin?.(record);
  };

  const handleLeaveClass = () => {
    setError(null);
    setStatusMessage(null);
    safeStorage.removeItem(STORAGE_KEYS.CLASS_JOINED);
    setJoinedClass(null);
    onLeave?.();
  };

  return (
    <section
      aria-labelledby="join-class-heading"
      className={`rounded-2xl border border-slate-700/80 bg-slate-900/90 p-4 text-slate-100 shadow-lg ${className}`.trim()}
    >
      <h2
        id="join-class-heading"
        className="text-base font-semibold text-white"
      >
        Join a Class
      </h2>

      {joinedClass ? (
        <div className="mt-3 space-y-3">
          <div className="rounded-xl border border-sky-500/40 bg-sky-950/30 p-3">
            <p className="text-xs uppercase tracking-wide text-sky-300">
              Current class
            </p>
            <p className="mt-1 text-xl font-bold tracking-wider text-white">
              {joinedClass.code}
            </p>
            {statusMessage && (
              <p className="mt-1 text-sm font-medium text-emerald-300" role="status">
                {statusMessage}
              </p>
            )}
          </div>

          <button
            type="button"
            onClick={handleLeaveClass}
            className="min-h-[44px] w-full rounded-xl border border-slate-600 bg-slate-800 px-4 py-2.5 text-sm font-medium text-slate-200 transition hover:border-rose-500/50 hover:bg-rose-950/40 hover:text-rose-200 active:scale-[0.99]"
          >
            Leave class
          </button>
        </div>
      ) : (
        <form onSubmit={handleJoinSubmit} className="mt-3 space-y-3" noValidate>
          <div>
            <label
              htmlFor="scientia-join-class-code"
              className="mb-1 block text-xs font-medium text-slate-300"
            >
              Class code from your teacher
            </label>
            <input
              id="scientia-join-class-code"
              type="text"
              inputMode="text"
              autoCapitalize="characters"
              autoComplete="off"
              spellCheck={false}
              placeholder="JUBA-73"
              maxLength={14}
              value={codeInput}
              onChange={(e) => handleCodeChange(e.target.value)}
              className="min-h-[44px] w-full rounded-xl border border-slate-600 bg-slate-950 px-3 py-2.5 font-mono text-base font-semibold uppercase tracking-wider text-white placeholder-slate-500 focus:border-sky-400 focus:outline-none focus:ring-2 focus:ring-sky-400/30"
            />
          </div>

          {error && (
            <p
              role="alert"
              className="rounded-xl border border-rose-500/40 bg-rose-950/50 px-3 py-2 text-xs text-rose-200"
            >
              {error}
            </p>
          )}

          <button
            type="submit"
            className="min-h-[44px] w-full rounded-xl bg-sky-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-sky-500 active:scale-[0.99]"
          >
            Join class
          </button>
        </form>
      )}

      <p className="mt-3 text-xs leading-relaxed text-slate-400">
        We cannot check if this class exists until your teacher sees your
        progress code.
      </p>
    </section>
  );
};

export default JoinClass;
