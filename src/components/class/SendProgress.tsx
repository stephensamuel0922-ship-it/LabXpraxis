import React, { useMemo, useState } from "react";
import { STORAGE_KEYS } from "../../storage/keys";
import {
  buildProgressPacket,
  encodePacket,
  type LabProgressLike,
  type ProgressPacket,
} from "../../storage/packet";
import { safeStorage } from "../../storage/safeStorage";
import type {
  ClassRecord,
  ProgressMap,
  StudentProfile,
} from "../../types/pathway";

export interface SendProgressProps {
  profile?: StudentProfile | null;
  joinedClass?: ClassRecord | null;
  progressByLab?: Record<string, LabProgressLike>;
  onNeedProfile?: () => void;
  onNeedJoinClass?: () => void;
  className?: string;
}

async function copyTextToClipboard(text: string): Promise<boolean> {
  try {
    if (
      typeof navigator !== "undefined" &&
      navigator.clipboard &&
      typeof navigator.clipboard.writeText === "function"
    ) {
      await navigator.clipboard.writeText(text);
      return true;
    }
  } catch {
    // Fall back to execCommand below.
  }

  try {
    if (typeof document === "undefined") {
      return false;
    }
    const textarea = document.createElement("textarea");
    textarea.value = text;
    textarea.setAttribute("readonly", "");
    textarea.style.position = "fixed";
    textarea.style.opacity = "0";
    document.body.appendChild(textarea);
    textarea.select();
    const ok = document.execCommand("copy");
    document.body.removeChild(textarea);
    return ok;
  } catch {
    return false;
  }
}

export const SendProgress: React.FC<SendProgressProps> = ({
  profile: controlledProfile,
  joinedClass: controlledJoinedClass,
  progressByLab: controlledProgress,
  onNeedProfile,
  onNeedJoinClass,
  className = "",
}) => {
  const [generatedCode, setGeneratedCode] = useState<string>("");
  const [generatedPacket, setGeneratedPacket] = useState<ProgressPacket | null>(
    null,
  );
  const [error, setError] = useState<string | null>(null);
  const [copied, setCopied] = useState<boolean>(false);

  const activeProfile = useMemo<StudentProfile | null>(() => {
    if (controlledProfile !== undefined) {
      return controlledProfile;
    }
    return safeStorage.getJson<StudentProfile | null>(
      STORAGE_KEYS.PROFILE,
      null,
    );
  }, [controlledProfile]);

  const activeClass = useMemo<ClassRecord | null>(() => {
    if (controlledJoinedClass !== undefined) {
      return controlledJoinedClass;
    }
    return safeStorage.getJson<ClassRecord | null>(
      STORAGE_KEYS.CLASS_JOINED,
      null,
    );
  }, [controlledJoinedClass]);

  const handleGenerate = () => {
    setError(null);
    setCopied(false);

    const currentProfile =
      controlledProfile !== undefined
        ? controlledProfile
        : safeStorage.getJson<StudentProfile | null>(STORAGE_KEYS.PROFILE, null);

    const currentClass =
      controlledJoinedClass !== undefined
        ? controlledJoinedClass
        : safeStorage.getJson<ClassRecord | null>(
            STORAGE_KEYS.CLASS_JOINED,
            null,
          );

    if (!currentClass) {
      setError("Join a class first before sending your progress.");
      return;
    }

    if (!currentProfile) {
      setError("Save your student name first before sending your progress.");
      return;
    }

    const currentProgress: Record<string, LabProgressLike> =
      controlledProgress !== undefined
        ? controlledProgress
        : safeStorage.getJson<ProgressMap>(STORAGE_KEYS.PROGRESS, {});

    const packet = buildProgressPacket({
      classCode: currentClass.code,
      studentId: currentProfile.id,
      studentName: currentProfile.displayName,
      progressByLab: currentProgress,
    });

    if (!packet) {
      setError("Could not build your progress code. Check your name and class.");
      return;
    }

    const encoded = encodePacket(packet);
    if (!encoded) {
      setError("Could not create progress code on this phone.");
      return;
    }

    setGeneratedPacket(packet);
    setGeneratedCode(encoded);
  };

  const handleCopy = async () => {
    if (!generatedCode) return;
    const ok = await copyTextToClipboard(generatedCode);
    if (ok) {
      setCopied(true);
      setError(null);
    } else {
      setError("Copy did not work automatically. Select the code box and copy it.");
    }
  };

  const whatsappHref = generatedCode
    ? `https://wa.me/?text=${encodeURIComponent(generatedCode)}`
    : undefined;

  return (
    <section
      aria-labelledby="send-progress-heading"
      className={`rounded-2xl border border-slate-700/80 bg-slate-900/90 p-4 text-slate-100 shadow-lg ${className}`.trim()}
    >
      <h2
        id="send-progress-heading"
        className="text-base font-semibold text-white"
      >
        Send Progress to Teacher
      </h2>

      {!activeClass ? (
        <div className="mt-3 rounded-xl border border-amber-500/30 bg-amber-950/30 p-3">
          <p className="text-sm text-amber-100">
            You have not joined a class yet. Join your teacher&apos;s class first.
          </p>
          {onNeedJoinClass && (
            <button
              type="button"
              onClick={onNeedJoinClass}
              className="mt-3 min-h-[44px] rounded-xl bg-amber-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-amber-500"
            >
              Join a class first
            </button>
          )}
        </div>
      ) : !activeProfile ? (
        <div className="mt-3 rounded-xl border border-amber-500/30 bg-amber-950/30 p-3">
          <p className="text-sm text-amber-100">
            Enter your student name first so your teacher knows whose work this is.
          </p>
          {onNeedProfile && (
            <button
              type="button"
              onClick={onNeedProfile}
              className="mt-3 min-h-[44px] rounded-xl bg-amber-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-amber-500"
            >
              Set my name
            </button>
          )}
        </div>
      ) : (
        <div className="mt-3 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2 rounded-xl bg-slate-800/70 px-3 py-2 text-xs text-slate-300">
            <span>
              Student:{" "}
              <strong className="text-white">{activeProfile.displayName}</strong>
            </span>
            <span>
              Class: <strong className="font-mono text-sky-300">{activeClass.code}</strong>
            </span>
          </div>

          <button
            type="button"
            onClick={handleGenerate}
            className="min-h-[44px] w-full rounded-xl bg-emerald-600 px-4 py-3 text-sm font-semibold text-white transition hover:bg-emerald-500 active:scale-[0.99]"
          >
            Send my progress to my teacher
          </button>
        </div>
      )}

      {error && (
        <p
          role="alert"
          className="mt-3 rounded-xl border border-rose-500/40 bg-rose-950/50 px-3 py-2 text-xs text-rose-200"
        >
          {error}
        </p>
      )}

      {generatedCode && generatedPacket && (
        <div className="mt-4 space-y-3 rounded-xl border border-emerald-500/30 bg-slate-950/90 p-3">
          <div className="flex items-center justify-between gap-2">
            <span className="text-xs font-medium text-emerald-300">
              Your progress code
            </span>
            <span className="text-xs text-slate-400">
              {generatedPacket.results.length}{" "}
              {generatedPacket.results.length === 1 ? "lab" : "labs"} included
            </span>
          </div>

          <textarea
            readOnly
            aria-label="Progress code"
            value={generatedCode}
            onFocus={(e) => e.currentTarget.select()}
            rows={4}
            className="w-full resize-none rounded-xl border border-slate-700 bg-slate-900 p-2.5 font-mono text-xs leading-relaxed text-emerald-200 focus:border-emerald-400 focus:outline-none"
          />

          <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
            <a
              href={whatsappHref}
              target="_blank"
              rel="noopener noreferrer"
              className="flex min-h-[44px] items-center justify-center rounded-xl bg-green-600 px-4 py-2.5 text-center text-sm font-semibold text-white transition hover:bg-green-500 active:scale-[0.99]"
            >
              Send on WhatsApp
            </a>

            <button
              type="button"
              onClick={handleCopy}
              className="min-h-[44px] rounded-xl border border-slate-600 bg-slate-800 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-slate-700 active:scale-[0.99]"
            >
              {copied ? "Copied!" : "Copy code"}
            </button>
          </div>

          <p className="text-xs text-slate-300">Send again after each lab.</p>
        </div>
      )}
    </section>
  );
};

export default SendProgress;
