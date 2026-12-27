import { useCallback, useMemo, useRef, useState } from 'react';
import { CircleAlert, CircleCheck, X } from 'lucide-react';
import { ToastContext } from './toastContextObject';

const STYLES = {
  success: 'border-green-300 bg-green-50 text-green-800',
  error: 'border-red-300 bg-red-50 text-red-800',
};

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([]);
  const nextId = useRef(0);

  const removeToast = useCallback((id) => {
    setToasts((current) => current.filter((t) => t.id !== id));
  }, []);

  const addToast = useCallback((type, message) => {
    nextId.current += 1;
    const id = nextId.current;
    setToasts((current) => [...current, { id, type, message }]);
    setTimeout(() => removeToast(id), 6000);
  }, [removeToast]);

  const toast = useMemo(() => ({
    success: (message) => addToast('success', message),
    error: (message) => addToast('error', message),
  }), [addToast]);

  return (
    <ToastContext.Provider value={toast}>
      {children}
      <div className="fixed inset-x-4 bottom-4 z-100 flex flex-col gap-2 sm:left-auto sm:w-80">
        {toasts.map((t) => {
          const Icon = t.type === 'success' ? CircleCheck : CircleAlert;
          return (
            <div
              key={t.id}
              role={t.type === 'error' ? 'alert' : 'status'}
              className={`flex items-start gap-3 rounded-lg border p-3 shadow-lg ${STYLES[t.type]}`}
            >
              <Icon className="h-5 w-5 shrink-0" />
              <p className="min-w-0 flex-1 text-sm break-words">{t.message}</p>
              <button type="button" onClick={() => removeToast(t.id)} aria-label="Close message">
                <X className="h-4 w-4" />
              </button>
            </div>
          );
        })}
      </div>
    </ToastContext.Provider>
  );
}