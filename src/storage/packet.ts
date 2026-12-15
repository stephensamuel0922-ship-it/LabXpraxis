export const PACKET_PREFIX = "SCIENTIA1-";
export const PACKET_VERSION = 1 as const;
export const DEFAULT_QUIZ_TOTAL = 5 as const;

/**
 * Valid teacher/student class code format: 3-10 uppercase letters, dash, 2 digits.
 * Example: JUBA-73
 */
export const CLASS_CODE_REGEX = /^[A-Z]{3,10}-\d{2}$/;

export interface ProgressPacketResult {
  labId: string;
  quizScore: number | null;
  quizTotal: number;
  completed: boolean;
  updatedAt: string;
}

export interface ProgressPacket {
  v: 1;
  classCode: string;
  studentId: string;
  studentName: string;
  results: ProgressPacketResult[];
  createdAt: string;
}

export type DecodePacketResult =
  | { ok: true; packet: ProgressPacket }
  | { ok: false; error: string };

export type ClassCodeValidationResult =
  | { ok: true; code: string }
  | { ok: false; error: string };

export interface LabProgressLike {
  quizBest?: number | null;
  quizLast?: number | null;
  quizScore?: number | null;
  quizTotal?: number;
  completed?: boolean;
  guidedFinished?: boolean;
  guidedStepsDone?: number;
  completedSteps?: string[];
  reportSaved?: boolean;
  reflectionsAnswered?: number;
  updatedAt?: string;
}

export interface BuildProgressPacketInput {
  classCode: string;
  studentId: string;
  studentName: string;
  progressByLab: Record<string, LabProgressLike>;
  createdAt?: string;
}

/**
 * Normalizes a class code by trimming whitespace and uppercasing.
 */
export function normalizeClassCode(code: string): string {
  if (typeof code !== "string") {
    return "";
  }
  return code.trim().toUpperCase();
}

/**
 * Returns true if the provided code matches ^[A-Z]{3,10}-\d{2}$ after trimming and uppercasing.
 */
export function isValidClassCode(code: string): boolean {
  if (typeof code !== "string") {
    return false;
  }
  return CLASS_CODE_REGEX.test(normalizeClassCode(code));
}

/**
 * Validates and normalizes a class code for teacher creation or student join flows.
 */
export function validateClassCode(code: string): ClassCodeValidationResult {
  const normalized = normalizeClassCode(code);
  if (!normalized) {
    return { ok: false, error: "Enter a class code, for example JUBA-73." };
  }
  if (!CLASS_CODE_REGEX.test(normalized)) {
    return {
      ok: false,
      error: "Class code must look like JUBA-73 (3 to 10 letters, a dash, and 2 numbers).",
    };
  }
  return { ok: true, code: normalized };
}

function bytesToBase64Url(bytes: Uint8Array): string {
  let binary = "";
  const chunkSize = 0x8000;
  for (let i = 0; i < bytes.length; i += chunkSize) {
    const chunk = bytes.subarray(i, i + chunkSize);
    binary += String.fromCharCode(...chunk);
  }
  return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

function base64UrlToBytes(base64Url: string): Uint8Array | null {
  if (!base64Url || !/^[A-Za-z0-9\-_]+={0,2}$/.test(base64Url)) {
    return null;
  }

  const unpadded = base64Url.replace(/=+$/, "");
  if (unpadded.length === 0 || unpadded.length % 4 === 1) {
    return null;
  }

  let base64 = unpadded.replace(/-/g, "+").replace(/_/g, "/");
  while (base64.length % 4 !== 0) {
    base64 += "=";
  }

  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i++) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes;
}

function isPlainObject(value: unknown): value is Record<string, unknown> {
  return typeof value === "object" && value !== null && !Array.isArray(value);
}

function isValidQuizScore(score: unknown, quizTotal: number): score is number | null {
  if (score === null) {
    return true;
  }
  return (
    typeof score === "number" &&
    Number.isFinite(score) &&
    Number.isInteger(score) &&
    score >= 0 &&
    score <= quizTotal
  );
}

function hasLabProgress(entry: LabProgressLike): boolean {
  const hasQuiz =
    (entry.quizScore !== undefined && entry.quizScore !== null) ||
    (entry.quizBest !== undefined && entry.quizBest !== null) ||
    (entry.quizLast !== undefined && entry.quizLast !== null);

  const hasSteps =
    entry.guidedFinished === true ||
    (typeof entry.guidedStepsDone === "number" && entry.guidedStepsDone > 0) ||
    (Array.isArray(entry.completedSteps) && entry.completedSteps.length > 0);

  const hasReflections =
    typeof entry.reflectionsAnswered === "number" && entry.reflectionsAnswered > 0;

  return (
    entry.completed === true ||
    entry.reportSaved === true ||
    hasQuiz ||
    hasSteps ||
    hasReflections
  );
}

function sanitizeResult(raw: unknown): ProgressPacketResult | null {
  if (!isPlainObject(raw)) {
    return null;
  }

  const labId = typeof raw.labId === "string" ? raw.labId.trim() : "";
  if (!labId) {
    return null;
  }

  const quizTotal =
    typeof raw.quizTotal === "number" &&
    Number.isFinite(raw.quizTotal) &&
    Number.isInteger(raw.quizTotal) &&
    raw.quizTotal > 0
      ? raw.quizTotal
      : DEFAULT_QUIZ_TOTAL;

  if (quizTotal !== DEFAULT_QUIZ_TOTAL) {
    return null;
  }

  if (!isValidQuizScore(raw.quizScore, quizTotal)) {
    return null;
  }

  if (typeof raw.completed !== "boolean") {
    return null;
  }

  const updatedAt = typeof raw.updatedAt === "string" ? raw.updatedAt.trim() : "";
  if (!updatedAt) {
    return null;
  }

  return {
    labId,
    quizScore: raw.quizScore,
    quizTotal,
    completed: raw.completed,
    updatedAt,
  };
}

/**
 * Builds a ProgressPacket from local student progress, including only labs that have progress.
 */
export function buildProgressPacket(input: BuildProgressPacketInput): ProgressPacket | null {
  try {
    const classCode = normalizeClassCode(input.classCode);
    const studentId = typeof input.studentId === "string" ? input.studentId.trim() : "";
    const studentName = typeof input.studentName === "string" ? input.studentName.trim() : "";

    if (!isValidClassCode(classCode) || !studentId || !studentName) {
      return null;
    }

    const nowIso = new Date().toISOString();
    const createdAt =
      typeof input.createdAt === "string" && input.createdAt.trim()
        ? input.createdAt.trim()
        : nowIso;

    const results: ProgressPacketResult[] = [];
    if (isPlainObject(input.progressByLab)) {
      for (const [rawLabId, entry] of Object.entries(input.progressByLab)) {
        const labId = rawLabId.trim();
        if (!labId || !entry || typeof entry !== "object") {
          continue;
        }
        if (!hasLabProgress(entry)) {
          continue;
        }

        const rawScore = entry.quizScore ?? entry.quizBest ?? entry.quizLast ?? null;
        const quizScore =
          typeof rawScore === "number" && Number.isFinite(rawScore)
            ? Math.max(0, Math.min(DEFAULT_QUIZ_TOTAL, Math.round(rawScore)))
            : null;

        const updatedAt =
          typeof entry.updatedAt === "string" && entry.updatedAt.trim()
            ? entry.updatedAt.trim()
            : createdAt;

        results.push({
          labId,
          quizScore,
          quizTotal: DEFAULT_QUIZ_TOTAL,
          completed: Boolean(entry.completed),
          updatedAt,
        });
      }
    }

    return {
      v: PACKET_VERSION,
      classCode,
      studentId,
      studentName,
      results,
      createdAt,
    };
  } catch {
    return null;
  }
}

/**
 * Encodes a ProgressPacket as JSON -> UTF-8 -> base64url with the SCIENTIA1- prefix.
 * Never throws; returns "" if encoding fails or the packet is invalid.
 */
export function encodePacket(packet: ProgressPacket): string {
  try {
    if (!isPlainObject(packet) || packet.v !== PACKET_VERSION) {
      return "";
    }

    const classCode = normalizeClassCode(packet.classCode);
    const studentId = typeof packet.studentId === "string" ? packet.studentId.trim() : "";
    const studentName = typeof packet.studentName === "string" ? packet.studentName.trim() : "";
    const createdAt = typeof packet.createdAt === "string" ? packet.createdAt.trim() : "";

    if (!classCode || !studentId || !studentName || !createdAt) {
      return "";
    }

    if (!Array.isArray(packet.results)) {
      return "";
    }

    const sanitizedResults: ProgressPacketResult[] = [];
    for (const item of packet.results) {
      const sanitized = sanitizeResult(item);
      if (sanitized) {
        sanitizedResults.push(sanitized);
      }
    }

    const normalizedPacket: ProgressPacket = {
      v: PACKET_VERSION,
      classCode,
      studentId,
      studentName,
      results: sanitizedResults,
      createdAt,
    };

    const json = JSON.stringify(normalizedPacket);
    const utf8Bytes = new TextEncoder().encode(json);
    const encoded = bytesToBase64Url(utf8Bytes);
    return `${PACKET_PREFIX}${encoded}`;
  } catch {
    return "";
  }
}

/**
 * Decodes and validates a SCIENTIA1- progress code.
 * Never throws. Optionally checks that the packet matches expectedClassCode.
 */
export function decodePacket(
  text: string,
  expectedClassCode?: string,
): DecodePacketResult {
  try {
    if (typeof text !== "string") {
      return { ok: false, error: "Please paste a progress code." };
    }

    const trimmed = text.trim();
    if (!trimmed) {
      return { ok: false, error: "Please paste a progress code." };
    }

    if (!trimmed.startsWith(PACKET_PREFIX)) {
      return {
        ok: false,
        error: `Invalid progress code. It must start with ${PACKET_PREFIX}.`,
      };
    }

    const payload = trimmed.slice(PACKET_PREFIX.length);
    const bytes = base64UrlToBytes(payload);
    if (!bytes) {
      return {
        ok: false,
        error: "Invalid progress code. Check that you copied the whole code.",
      };
    }

    const jsonText = new TextDecoder("utf-8", { fatal: true }).decode(bytes);
    const parsed: unknown = JSON.parse(jsonText);

    if (!isPlainObject(parsed)) {
      return { ok: false, error: "Invalid progress code format." };
    }

    if (parsed.v !== PACKET_VERSION) {
      return { ok: false, error: "Unsupported progress code version." };
    }

    const classCode =
      typeof parsed.classCode === "string" ? normalizeClassCode(parsed.classCode) : "";
    const studentId = typeof parsed.studentId === "string" ? parsed.studentId.trim() : "";
    const studentName = typeof parsed.studentName === "string" ? parsed.studentName.trim() : "";
    const createdAt = typeof parsed.createdAt === "string" ? parsed.createdAt.trim() : "";

    if (!classCode || !studentId || !studentName || !createdAt) {
      return { ok: false, error: "Invalid progress code: missing student or class details." };
    }

    if (expectedClassCode !== undefined) {
      const expectedNormalized = normalizeClassCode(expectedClassCode);
      if (expectedNormalized && classCode !== expectedNormalized) {
        return { ok: false, error: `This code is not for ${expectedNormalized}.` };
      }
    }

    if (!isValidClassCode(classCode)) {
      return { ok: false, error: "Invalid class code inside progress packet." };
    }

    if (!Array.isArray(parsed.results)) {
      return { ok: false, error: "Invalid progress code: missing lab results." };
    }

    const results: ProgressPacketResult[] = [];
    for (const item of parsed.results) {
      const sanitized = sanitizeResult(item);
      if (!sanitized) {
        return { ok: false, error: "Invalid progress code: corrupted lab result." };
      }
      results.push(sanitized);
    }

    return {
      ok: true,
      packet: {
        v: PACKET_VERSION,
        classCode,
        studentId,
        studentName,
        results,
        createdAt,
      },
    };
  } catch {
    return {
      ok: false,
      error: "Invalid progress code. Check that you copied the whole code.",
    };
  }
}
