const API_BASE = import.meta.env.PROD
  ? 'https://moneywise-backend-production-72f0297e.up.railway.app/api'
  : '/moneywise-backend/api';
async function parseError(response, fallback) {
  const text = await response.text();
  const trimmed = text.trim();

  try {
    const data = JSON.parse(trimmed);
    return data.error || data.message || fallback;
  } catch {
    const match = trimmed.match(/<b>Message<\/b>\s*([^<]+)/i);
    if (match?.[1]) {
      return match[1].trim();
    }
    return trimmed ? `${fallback}: ${trimmed.slice(0, 120)}` : fallback;
  }
}

async function requestJson(path, options, fallbackError) {
  const res = await fetch(`${API_BASE}${path}`, options);
  if (!res.ok) {
    throw new Error(await parseError(res, `${fallbackError} (${res.status})`));
  }

  const text = await res.text();
  if (!text.trim()) {
    return null;
  }

  try {
    return JSON.parse(text);
  } catch {
    throw new Error(`Invalid JSON from ${path}: ${text.trim().slice(0, 120)}`);
  }
}

function asArray(data) {
  return Array.isArray(data) ? data : [];
}

export async function fetchTransactions() {
  return asArray(await requestJson('/transactions', undefined, 'Failed to load transactions'));
}

export async function fetchBalance() {
  const data = await requestJson('/balance', undefined, 'Failed to load balance');
  return data && data.balance !== undefined ? data.balance : null;
}

export async function createTransaction(payload) {
  return requestJson(
    '/transactions',
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload),
    },
    'Could not save transaction'
  );
}

export async function fetchMonthlyReport(month, year) {
  const params = new URLSearchParams({
    month: String(month),
    year: String(year),
  });
  return requestJson(`/report?${params}`, undefined, 'Failed to load report');
}

export async function searchTransactions(q) {
  const params = new URLSearchParams({ q: q.trim() });
  return asArray(await requestJson(`/search?${params}`, undefined, 'Search failed'));
}

export async function filterTransactionsByCategory(category) {
  const params = new URLSearchParams({ category });
  return asArray(
    await requestJson(`/transactions/by-category?${params}`, undefined, 'Category filter failed')
  );
}

export async function filterTransactionsByType(type) {
  const params = new URLSearchParams({ type });
  return asArray(
    await requestJson(`/transactions/by-type?${params}`, undefined, 'Type filter failed')
  );
}

export async function filterTransactionsByDateRange(startDate, endDate) {
  const params = new URLSearchParams({ startDate, endDate });
  return asArray(
    await requestJson(`/transactions/by-date?${params}`, undefined, 'Date filter failed')
  );
}