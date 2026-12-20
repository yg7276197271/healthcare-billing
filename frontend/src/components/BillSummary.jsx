import { formatMoney } from '../utils/money.js';

function BillSummary({ bill }) {
  return (
    <section className="bill">
      <h2>Bill</h2>
      <p className="bill-facts">
        Doctor experience: {bill.doctorExperienceYears} yrs · Earlier completed visits:{' '}
        {bill.priorCompletedVisits}
      </p>
      <table>
        <tbody>
          <tr>
            <td>Consultation fee</td>
            <td>{formatMoney(bill.consultationFee)}</td>
          </tr>
          <tr>
            <td>Discount ({bill.discountPercent}%)</td>
            <td>− {formatMoney(bill.discountAmount)}</td>
          </tr>
          <tr>
            <td>Amount before tax</td>
            <td>{formatMoney(bill.taxableAmount)}</td>
          </tr>
          <tr>
            <td>GST ({bill.gstPercent}%)</td>
            <td>+ {formatMoney(bill.gstAmount)}</td>
          </tr>
          <tr className="total">
            <td>Total</td>
            <td>{formatMoney(bill.totalAmount)}</td>
          </tr>
          <tr>
            <td>Insurance pays</td>
            <td>{formatMoney(bill.insuranceAmount)}</td>
          </tr>
          <tr className="copay">
            <td>Patient co-pay</td>
            <td>{formatMoney(bill.copayAmount)}</td>
          </tr>
        </tbody>
      </table>
    </section>
  );
}

export default BillSummary;
