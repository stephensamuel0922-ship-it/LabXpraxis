export type ClassRole = "teacher" | "student";

export interface StudentProfile {
  id: string;
  displayName: string;
  createdAt: string;
}

export interface ClassRecord {
  code: string;
  name: string;
  role: ClassRole;
  createdAt: string;
}

export interface LabProgressEntry {
  doLabOpened?: boolean;
  completedSteps?: string[];
  guidedStepsDone?: number;
  guidedFinished?: boolean;
  quizBest?: number | null;
  quizLast?: number | null;
  quizScore?: number | null;
  quizTotal?: number;
  reportSaved?: boolean;
  reflections?: Record<string, string>;
  reflectionsAnswered?: number;
  completed?: boolean;
  updatedAt?: string;
}

export type ProgressMap = Record<string, LabProgressEntry>;
