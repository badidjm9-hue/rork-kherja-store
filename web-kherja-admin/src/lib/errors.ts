export type ErrorKind = "offline" | "timeout" | "session" | "forbidden" | "server" | "unknown";

/** Names the cause of a failed request so the UI can propose the right recovery. */
export function errorKind(error: unknown, online = true): ErrorKind {
  const text = (error instanceof Error ? `${error.name} ${error.message}` : String(error)).toLowerCase();
  if (!online || /failed to fetch|networkerror|network request failed|load failed/.test(text)) return "offline";
  if (/timeout|timed out|aborterror/.test(text)) return "timeout";
  if (/jwt expired|invalid jwt|refresh token|session (expired|missing)/.test(text)) return "session";
  if (/permission denied|not authorized|forbidden|row-level security/.test(text)) return "forbidden";
  if (/\b50[0234]\b|internal server error|bad gateway|service unavailable/.test(text)) return "server";
  return "unknown";
}

/** [title fr, title ar, advice fr, advice ar] */
export const ERROR_COPY: Record<ErrorKind, [string, string, string, string]> = {
  offline: ["Connexion indisponible", "لا يوجد اتصال", "Vérifiez votre connexion Internet puis réessayez.", "تحقق من اتصالك بالإنترنت ثم أعد المحاولة."],
  timeout: ["Délai dépassé", "انتهت المهلة", "Le serveur met trop de temps à répondre. Réessayez.", "تأخر الخادم في الرد. أعد المحاولة."],
  session: ["Session expirée", "انتهت الجلسة", "Reconnectez-vous pour continuer.", "سجّل الدخول من جديد للمتابعة."],
  forbidden: ["Accès refusé", "تم رفض الوصول", "Votre rôle ne permet pas cette action. Contactez un super administrateur.", "دورك لا يسمح بهذا الإجراء. تواصل مع المشرف العام."],
  server: ["Service indisponible", "الخدمة غير متاحة", "Réessayez dans quelques instants.", "أعد المحاولة بعد قليل."],
  unknown: ["Impossible de charger les données", "تعذر تحميل البيانات", "Réessayez. Si le problème persiste, transmettez le détail ci-dessous.", "أعد المحاولة. إذا استمرت المشكلة، أرسل التفاصيل أدناه."],
};
