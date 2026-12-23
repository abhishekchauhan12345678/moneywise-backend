import { useState } from 'react';

const TODAY = new Date().toISOString().slice(0, 10);

const CATEGORIES_BY_TYPE = {
  INCOME: [
    'SALARY',
    'FREELANCE',
    'BUSINESS',
    'INVESTMENT',
    'RENTAL_INCOME',
    'REFUND',
    'GIFT',
  ],
  EXPENSE: [
    'FOOD',
    'TRANSPORT',
    'SHOPPING',
    'EDUCATION',
    'ENTERTAINMENT',
    'HEALTH',
    'BILLS',
    'RENT',
    'TRAVEL',
    'OTHER',
  ],
};

function formatLabel(enumValue) {
  return enumValue
    .toLowerCase()
    .split('_')
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ');
}

export default function TransactionForm({ onSubmit }) {
  const [type, setType] = useState('EXPENSE');
  const [category, setCategory] = useState(CATEGORIES_BY_TYPE.EXPENSE[0]);
  const [amount, setAmount] = useState('');
  const [date, setDate] = useState(TODAY);
  const [description, setDescription] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const availableCategories = CATEGORIES_BY_TYPE[type] ?? [];

  function handleTypeChange(e) {
    const nextType = e.target.value;
    setType(nextType);
    setCategory(CATEGORIES_BY_TYPE[nextType]?.[0] ?? '');
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const numericAmount = Number(amount);
    if (!Number.isFinite(numericAmount) || numericAmount <= 0) return;

    setSubmitting(true);
    try {
      await onSubmit({
        type,
        amount: numericAmount,
        date,
        category,
        description: description.trim(),
      });
      setAmount('');
      setDescription('');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <form className="card tx-form" onSubmit={handleSubmit}>
      <select value={type} onChange={handleTypeChange}>
        <option value="EXPENSE">Expense</option>
        <option value="INCOME">Income</option>
      </select>

      <select value={category} onChange={(e) => setCategory(e.target.value)}>
        {availableCategories.map((item) => (
          <option key={item} value={item}>
            {formatLabel(item)}
          </option>
        ))}
      </select>

      <input
        type="number"
        step="0.01"
        min="0.01"
        placeholder="Amount (INR)"
        value={amount}
        onChange={(e) => setAmount(e.target.value)}
        required
      />

      <input
        type="date"
        min ={TODAY}
        value={date}
        onChange={(e) => setDate(e.target.value)}
        required
      />

      <input
        type="text"
        placeholder="Description"
        value={description}
        onChange={(e) => setDescription(e.target.value)}
      />

      <button type="submit" disabled={submitting}>
        {submitting ? 'Saving...' : 'Add'}
      </button>
    </form>
  );
}