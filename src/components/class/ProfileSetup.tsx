import React, { useEffect, useState } from "react";
import { STORAGE_KEYS } from "../../storage/keys";
import { safeStorage } from "../../storage/safeStorage";
import type { StudentProfile } from "../../types/pathway";

export interface ProfileSetupProps {
  profile?: StudentProfile | null;
  onSave?: (profile: StudentProfile) => void;
  className?: string;
}

function generateLocalId(): string {
  try {
    if (
      typeof crypto !== "undefined" &&
      typeof crypto.randomUUID === "function"
    ) {
      return `stu_${crypto.randomUUID()}`;
    }
  } catch {
    // Fall back below if randomUUID is unavailable.
  }
  const timePart = Date.now().toString(36);
  const randPart = Math.random().toString(36).slice(2, 10);
  return `stu_${timePart}_${randPart}`;
}

function splitDisplayName(displayName: string): {
  firstName: string;
  initial: string;
} {
  const parts = displayName.trim().split(/\s+/);
  if (parts.length >= 2) {
    return {
      firstName: parts[0] ?? "",
      initial: (parts[1] ?? "").slice(0, 1).toUpperCase(),
    };
  }
  return {
    firstName: parts[0] ?? "",
    initial: "",
  };
}

function formatFirstName(raw: string): string {
  const trimmed = raw.trim();
  if (!trimmed) return "";
  return trimmed.charAt(0).toUpperCase() + trimmed.slice(1);
}

export const ProfileSetup: React.FC<ProfileSetupProps> = ({
  profile: controlledProfile,
  onSave,
  className = "",
}) => {
  const [savedProfile, setSavedProfile] = useState<StudentProfile | null>(() => {
    if (controlledProfile !== undefined) {
      return controlledProfile;
    }
    return safeStorage.getJson<StudentProfile | null>(
      STORAGE_KEYS.PROFILE,
      null,
    );
  });

  const initialParts = splitDisplayName(savedProfile?.displayName ?? "");
  const [firstName, setFirstName] = useState<string>(initialParts.firstName);
  const [initialLetter, setInitialLetter] = useState<string>(
    initialParts.initial,
  );
  const [isEditing, setIsEditing] = useState<boolean>(!savedProfile);
  const [error, setError] = useState<string | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);

  useEffect(() => {
    if (controlledProfile !== undefined) {
      setSavedProfile(controlledProfile);
      if (controlledProfile) {
        const parts = splitDisplayName(controlledProfile.displayName);
        setFirstName(parts.firstName);
        setInitialLetter(parts.initial);
        setIsEditing(false);
      } else {
        setFirstName("");
        setInitialLetter("");
        setIsEditing(true);
      }
    }
  }, [controlledProfile]);

  const handleFirstNameChange = (value: string) => {
    setError(null);
    setStatusMessage(null);
    setFirstName(value);
  };

  const handleInitialChange = (value: string) => {
    setError(null);
    setStatusMessage(null);
    const lettersOnly = value.replace(/[^A-Za-z]/g, "").slice(0, 1).toUpperCase();
    setInitialLetter(lettersOnly);
  };

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    setError(null);
    setStatusMessage(null);

    const trimmedFirst = firstName.trim();
    const trimmedInitial = initialLetter.trim().toUpperCase();

    if (!trimmedFirst) {
      setError("Enter your first name.");
      return;
    }

    if (trimmedFirst.includes("@") || /\d/.test(trimmedFirst)) {
      setError("First name only. Do not enter an email or phone number.");
      return;
    }

    if (/\s/.test(trimmedFirst)) {
      setError("Enter your first name only, without a surname.");
      return;
    }

    if (!/^[A-Za-zÀ-ÖØ-öø-ÿ'-]{2,24}$/.test(trimmedFirst)) {
      setError("Use 2 to 24 letters for your first name.");
      return;
    }

    if (!/^[A-Z]$/.test(trimmedInitial)) {
      setError("Enter one letter for your second initial (for example, K).");
      return;
    }

    const displayName = `${formatFirstName(trimmedFirst)} ${trimmedInitial}`;
    const nextProfile: StudentProfile = {
      id: savedProfile?.id || generateLocalId(),
      displayName,
      createdAt: savedProfile?.createdAt || new Date().toISOString(),
    };

    const stored = safeStorage.setJson(STORAGE_KEYS.PROFILE, nextProfile);
    if (!stored) {
      setError("Could not save on this device. Please check storage space.");
      return;
    }

    setSavedProfile(nextProfile);
    setFirstName(formatFirstName(trimmedFirst));
    setInitialLetter(trimmedInitial);
    setIsEditing(false);
    setStatusMessage(`Saved as ${nextProfile.displayName}.`);
    onSave?.(nextProfile);
  };

  const previewName =
    firstName.trim() || initialLetter.trim()
      ? `${formatFirstName(firstName) || "First"} ${initialLetter.trim().toUpperCase() || "X"}`
      : "Achol K";

  return (
    <section
      aria-labelledby="profile-setup-heading"
      className={`rounded-2xl border border-slate-700/80 bg-slate-900/90 p-4 text-slate-100 shadow-lg ${className}`.trim()}
    >
      <div className="flex items-start justify-between gap-3">
        <div>
          <h2
            id="profile-setup-heading"
            className="text-base font-semibold text-white"
          >
            Your Student Name
          </h2>
          <p className="mt-1 text-xs text-slate-400">
            We only keep this on your phone.
          </p>
        </div>
        {savedProfile && !isEditing && (
          <button
            type="button"
            onClick={() => {
              setIsEditing(true);
              setStatusMessage(null);
              setError(null);
            }}
            className="min-h-[44px] min-w-[44px] rounded-xl border border-slate-600 bg-slate-800 px-3 py-2 text-xs font-medium text-slate-200 transition hover:bg-slate-700 active:scale-[0.99]"
          >
            Edit
          </button>
        )}
      </div>

      {savedProfile && !isEditing ? (
        <div className="mt-3 rounded-xl border border-emerald-500/30 bg-emerald-950/30 p-3">
          <p className="text-xs uppercase tracking-wide text-emerald-300">
            Student profile ready
          </p>
          <p className="mt-1 text-lg font-bold text-white">
            {savedProfile.displayName}
          </p>
          {statusMessage && (
            <p className="mt-1 text-xs text-emerald-300" role="status">
              {statusMessage}
            </p>
          )}
        </div>
      ) : (
        <form onSubmit={handleSubmit} className="mt-4 space-y-3" noValidate>
          <p className="text-xs text-slate-300">
            Enter your first name and ONE letter, for example{" "}
            <span className="font-semibold text-white">Achol K</span>. No
            surname, phone or email.
          </p>

          <div className="grid grid-cols-1 gap-3 sm:grid-cols-[1fr_110px]">
            <div>
              <label
                htmlFor="scientia-student-first-name"
                className="mb-1 block text-xs font-medium text-slate-300"
              >
                First name
              </label>
              <input
                id="scientia-student-first-name"
                type="text"
                inputMode="text"
                autoComplete="given-name"
                placeholder="Achol"
                maxLength={24}
                value={firstName}
                onChange={(e) => handleFirstNameChange(e.target.value)}
                className="min-h-[44px] w-full rounded-xl border border-slate-600 bg-slate-950 px-3 py-2.5 text-sm text-white placeholder-slate-500 focus:border-emerald-400 focus:outline-none focus:ring-2 focus:ring-emerald-400/30"
              />
            </div>

            <div>
              <label
                htmlFor="scientia-student-initial"
                className="mb-1 block text-xs font-medium text-slate-300"
              >
                One letter
              </label>
              <input
                id="scientia-student-initial"
                type="text"
                inputMode="text"
                autoCapitalize="characters"
                placeholder="K"
                maxLength={1}
                value={initialLetter}
                onChange={(e) => handleInitialChange(e.target.value)}
                className="min-h-[44px] w-full rounded-xl border border-slate-600 bg-slate-950 px-3 py-2.5 text-center text-sm font-bold uppercase text-white placeholder-slate-500 focus:border-emerald-400 focus:outline-none focus:ring-2 focus:ring-emerald-400/30"
              />
            </div>
          </div>

          <div className="rounded-xl bg-slate-800/70 px-3 py-2 text-xs text-slate-300">
            Shown to teacher:{" "}
            <span className="font-semibold text-white">{previewName}</span>
          </div>

          {error && (
            <p
              role="alert"
              className="rounded-xl border border-rose-500/40 bg-rose-950/50 px-3 py-2 text-xs text-rose-200"
            >
              {error}
            </p>
          )}

          <div className="flex flex-wrap gap-2">
            <button
              type="submit"
              className="min-h-[44px] flex-1 rounded-xl bg-emerald-600 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-emerald-500 active:scale-[0.99]"
            >
              Save my name
            </button>
            {savedProfile && (
              <button
                type="button"
                onClick={() => {
                  const parts = splitDisplayName(savedProfile.displayName);
                  setFirstName(parts.firstName);
                  setInitialLetter(parts.initial);
                  setIsEditing(false);
                  setError(null);
                }}
                className="min-h-[44px] min-w-[44px] rounded-xl border border-slate-600 bg-slate-800 px-4 py-2.5 text-sm font-medium text-slate-200 transition hover:bg-slate-700"
              >
                Cancel
              </button>
            )}
          </div>
        </form>
      )}
    </section>
  );
};

export default ProfileSetup;
