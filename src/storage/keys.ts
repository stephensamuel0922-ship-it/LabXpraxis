export const STORAGE_PREFIX = "scientia.v2." as const;

export const STORAGE_KEYS = {
  PROFILE: "scientia.v2.profile",
  CLASS_JOINED: "scientia.v2.class.joined",
  CLASS_OWNED: "scientia.v2.class.owned",
  PROGRESS: "scientia.v2.progress",
  CLASS_INBOX_PREFIX: "scientia.v2.class.inbox.",
  MODE_PREFIX: "scientia.v2.mode.",
} as const;

export function classInboxKey(classCode: string): string {
  return `${STORAGE_KEYS.CLASS_INBOX_PREFIX}${classCode.trim().toUpperCase()}`;
}

export function labModeKey(labId: string): string {
  return `${STORAGE_KEYS.MODE_PREFIX}${labId.trim()}`;
}
