export function formatDate(date) {
  if (Array.isArray(date)) {
    const [year, month, day] = date;
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
  }
  return date ?? '';
}

export function formatINR(value) {
  const numeric = Number(value ?? 0);
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2,
  }).format(Number.isFinite(numeric) ? numeric : 0);
}

export function computeTotals(transactions) {
  return transactions.reduce(
    (acc, tx) => {
      const amount = Number(tx.amount ?? 0);
      if (tx.type === 'INCOME') acc.income += amount;
      if (tx.type === 'EXPENSE') acc.expense += amount;
      return acc;
    },
    { income: 0, expense: 0 }
  );
}