import { useEffect, useState } from 'react';
import {
  fetchTransactions,
  fetchBalance,
  createTransaction,
  fetchMonthlyReport,
  searchTransactions,
  filterTransactionsByCategory,
  filterTransactionsByType,
  filterTransactionsByDateRange,
} from './api/moneywiseApi';
import { computeTotals, formatINR } from './utils/formatters';
import BalanceCard from './components/BalanceCard';
import TransactionForm from './components/TransactionForm';
import FilterBar from './components/FilterBar';
import TransactionTable from './components/TransactionTable';

const MONTHS = [
  'Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun',
  'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec',
];

export default function App() {
  const now = new Date();

  const [allTransactions, setAllTransactions] = useState([]);
  const [transactions, setTransactions] = useState([]);
  const [balance, setBalance] = useState(null);
  const [loading, setLoading] = useState(true);
  const [filtering, setFiltering] = useState(false);
  const [error, setError] = useState('');

  const [reportMonth, setReportMonth] = useState(now.getMonth() + 1);
  const [reportYear, setReportYear] = useState(now.getFullYear());
  const [report, setReport] = useState(null);

  async function loadReport(month = reportMonth, year = reportYear) {
    const data = await fetchMonthlyReport(month, year);
    setReport(data);
  }

  async function loadDashboard() {
    try {
      setError('');
      const [txList, bal] = await Promise.all([
        fetchTransactions(),
        fetchBalance(),
      ]);
      const safeList = Array.isArray(txList) ? txList : [];
      setAllTransactions(safeList);
      setTransactions(safeList);
      setBalance(bal);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  async function runQuery(queryFn) {
    const list = await queryFn();
   console.log('FILTER RESULT:', list);
    setTransactions(Array.isArray(list) ? list : []);
    try {
      setError('');
      setFiltering(true);
      const list = await queryFn();
      setTransactions(Array.isArray(list) ? list : []);
    } catch (err) {
      setError(err.message);
    } finally {
      setFiltering(false);
    }
  }

  useEffect(() => {
    loadDashboard();
  }, []);

  useEffect(() => {
    loadReport(reportMonth, reportYear).catch((err) => setError(err.message));
  }, [reportMonth, reportYear]);

  async function handleAddTransaction(payload) {
    try {
      setError('');
      await createTransaction(payload);
      await loadDashboard();
      await loadReport(reportMonth, reportYear);
    } catch (err) {
      setError(err.message);
    }
  }

  const { income, expense } = computeTotals(allTransactions);
  const displayBalance = balance ?? income - expense;

  return (
    <main className="dashboard">
      <h1>MoneyWise</h1>

      {error && (
        <div className="modal-backdrop" role="dialog" aria-modal="true">
          <div className="modal-card">
            <h3>Action Failed</h3>
            <p>{error}</p>
            <button type="button" onClick={() => setError('')}>
              OK
            </button>
          </div>
        </div>
      )}

      <section className="cards-grid">
        <BalanceCard label="Balance" amount={displayBalance} tone="primary" />
        <BalanceCard label="Income" amount={income} tone="income" />
        <BalanceCard label="Expense" amount={expense} tone="expense" />
      </section>

      <TransactionForm onSubmit={handleAddTransaction} />

      <section className="card report-section">
        <div className="report-header">
          <h2>Monthly Report</h2>
          <div className="report-controls">
            <select
              value={reportMonth}
              onChange={(e) => setReportMonth(Number(e.target.value))}
            >
              {MONTHS.map((label, idx) => (
                <option key={label} value={idx + 1}>
                  {label}
                </option>
              ))}
            </select>

            <input
              type="number"
              min="2000"
              max="2100"
              value={reportYear}
              onChange={(e) => setReportYear(Number(e.target.value))}
            />
          </div>
        </div>

        {report && (
          <>
            <div className="report-summary">
              <span className="report-summary__label">Monthly Savings</span>
              <span className="report-summary__value">
                {formatINR(report.monthlySavings)}
              </span>
            </div>

            <ul className="category-breakdown">
              {Object.entries(report.categoryExpenses ?? {}).map(([cat, amt]) => (
                <li key={cat}>
                  <span>{cat}</span>
                  <strong>{formatINR(amt)}</strong>
                </li>
              ))}
            </ul>
          </>
        )}
      </section>

      <FilterBar
        onSearch={(q) => runQuery(() => searchTransactions(q))}
        onFilterCategory={(cat) => runQuery(() => filterTransactionsByCategory(cat))}
        onFilterType={(type) => runQuery(() => filterTransactionsByType(type))}
        onFilterDate={(start, end) =>
          runQuery(() => filterTransactionsByDateRange(start, end))
        }
        onReset={() => runQuery(fetchTransactions)}
      />

      {filtering && <p className="filter-status">Filtering transactions...</p>}

      {loading ? (
        <p>Loading transactions...</p>
      ) : (
        <TransactionTable transactions={transactions} />
      )}
    </main>
  );
}