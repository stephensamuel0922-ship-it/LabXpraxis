const memoryFallback = new Map<string, string>();

function getLocalStorage(): Storage | null {
  try {
    if (typeof window === "undefined" || !("localStorage" in window)) {
      return null;
    }
    const storage = window.localStorage;
    const probeKey = "__scientia_probe__";
    storage.setItem(probeKey, "1");
    storage.removeItem(probeKey);
    return storage;
  } catch {
    return null;
  }
}

export const safeStorage = {
  isAvailable(): boolean {
    return getLocalStorage() !== null;
  },

  getItem(key: string): string | null {
    try {
      const storage = getLocalStorage();
      if (storage) {
        return storage.getItem(key);
      }
      return memoryFallback.get(key) ?? null;
    } catch {
      return memoryFallback.get(key) ?? null;
    }
  },

  setItem(key: string, value: string): boolean {
    try {
      memoryFallback.set(key, value);
      const storage = getLocalStorage();
      if (storage) {
        storage.setItem(key, value);
      }
      return true;
    } catch {
      return false;
    }
  },

  removeItem(key: string): boolean {
    try {
      memoryFallback.delete(key);
      const storage = getLocalStorage();
      if (storage) {
        storage.removeItem(key);
      }
      return true;
    } catch {
      return false;
    }
  },

  getJson<T>(key: string, fallback: T): T {
    try {
      const raw = safeStorage.getItem(key);
      if (raw === null || raw === "") {
        return fallback;
      }
      const parsed: unknown = JSON.parse(raw);
      return parsed as T;
    } catch {
      return fallback;
    }
  },

  setJson<T>(key: string, value: T): boolean {
    try {
      const serialized = JSON.stringify(value);
      return safeStorage.setItem(key, serialized);
    } catch {
      return false;
    }
  },
};
