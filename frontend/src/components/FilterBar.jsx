import { useState } from 'react';

const ALL_CATEGORIES = [
  'SALARY', 'FREELANCE', 'BUSINESS', 'INVESTMENT', 'RENTAL_INCOME', 'REFUND', 'GIFT',
  'FOOD', 'TRANSPORT', 'SHOPPING', 'EDUCATION', 'ENTERTAINMENT', 'HEALTH', 'BILLS', 'RENT', 'TRAVEL', 'OTHER',
];

export default function FilterBar({ onSearch, onFilterCategory, onFilterType, onFilterDate, onReset }) {
  const [q, setQ] = useState('');
  const [type, setType] = useState('');
  const [category, setCategory] = useState('');
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');

  function handleReset() {
    setQ('');
    setType('');
    setCategory('');
    setStartDate('');
    setEndDate('');
    onReset();
  }

  return (
    <div className="card filter-bar">
      <div className="filter-row">
        <input
          type="text"
          placeholder="Search description..."
          value={q}
          onChange={(e) => setQ(e.target.value)}
        />
        <button type="button" onClick={() => q.trim() && onSearch(q.trim())}>
          Search
        </button>
      </div>

      <div className="filter-row">
        <select
          value={type}
          onChange={(e) => {
            const next = e.target.value;
            setType(next);
            if (next) onFilterType(next);
            else onReset();
          }}
        >
          <option value="">All Types</option>
          <option value="INCOME">Income</option>
          <option value="EXPENSE">Expense</option>
        </select>

        <select
          value={category}
          onChange={(e) => {
            const next = e.target.value;
            setCategory(next);
            if (next) onFilterCategory(next);
            else onReset();
          }}
        >
          <option value="">All Categories</option>
          {ALL_CATEGORIES.map((cat) => (
            <option key={cat} value={cat}>{cat}</option>
          ))}
        </select>
      </div>

      <div className="filter-row">
        <input type="date" value={startDate} onChange={(e) => setStartDate(e.target.value)} />
        <input type="date" value={endDate} onChange={(e) => setEndDate(e.target.value)} />
        <button
          type="button"
          onClick={() => startDate && endDate && onFilterDate(startDate, endDate)}
        >
          Date Range
        </button>
        <button type="button" onClick={handleReset}>Reset</button>
      </div>
    </div>
  );
}