import { toast } from 'sonner';

export const notifyApiError = (err: unknown, fallback: string) => {
  const data = (err as { response?: { data?: { message?: string } | string } })?.response?.data;
  const msg = typeof data === 'string' && data ? data : (typeof data === 'object' ? data?.message : undefined);
  toast.error(msg || fallback);
};
