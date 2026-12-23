import { formatINR } from '../utils/formatters';

export default function BalanceCard({ label, amount, tone = 'neutral' }) {
  return (
    <div className={`card balance-card balance-card--${tone}`}>
      <p className="balance-card__label">{label}</p>
      <h2 className="balance-card__amount">{formatINR(amount)}</h2>
    </div>
  );
}


