// Simple Pub/Sub (Observer pattern) for UI updates.
const listeners = new Map<string, Set<(payload: any) => void>>();

export function on(event: string, handler: (payload: any) => void) {
  if (!listeners.has(event)) listeners.set(event, new Set());
  listeners.get(event)!.add(handler);
}

export function off(event: string, handler: (payload: any) => void) {
  listeners.get(event)?.delete(handler);
}

export function emit(event: string, payload?: any) {
  listeners.get(event)?.forEach(h => h(payload));
}