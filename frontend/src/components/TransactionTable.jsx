import { formatDate, formatINR } from '../utils/formatters';

export default function TransactionTable({ transactions = [] }) {
  if (transactions.length === 0) {
    return <p className="empty-state">No transactions yet.</p>;
  }

  return (
    <table className="tx-table">
      <thead>
        <tr>
          <th>Date</th>
          <th>Type</th>
          <th>Category</th>
          <th>Description</th>
          <th>Amount</th>
        </tr>
      </thead>
      <tbody>
        {transactions.map((tx, index) => (
          <tr key={tx.id ?? index}>
            <td>{formatDate(tx.date)}</td>
            <td>{tx.type}</td>
            <td>{tx.category}</td>
            <td>{tx.description}</td>
            <td>{formatINR(tx.amount)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}