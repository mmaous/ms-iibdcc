import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-bill-details',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="card" *ngIf="bill()">
      <div class="card-header bg-primary text-white">
        Invoice #{{ bill().id }} — {{ bill().billingDate | date:'medium' }}
      </div>
      <div class="card-body">
        <h5>Customer Information</h5>
        <p><strong>Name:</strong> {{ bill().customer?.name }} | <strong>Email:</strong> {{ bill().customer?.email }}</p>
        <hr>
        <h5>Product Line Items</h5>
        <table class="table table-sm">
          <thead>
            <tr><th>Product</th><th>Unit Price</th><th>Quantity</th><th>Subtotal</th></tr>
          </thead>
          <tbody>
            <tr *ngFor="let item of bill().productItems">
              <td>{{ item.product?.name }}</td>
              <td>{{ item.price | number:'1.2-2' }} MAD</td>
              <td>{{ item.quantity }}</td>
              <td>{{ (item.price * item.quantity) | number:'1.2-2' }} MAD</td>
            </tr>
          </tbody>
          <tfoot>
            <tr class="table-secondary">
              <th colspan="3" class="text-end">Total Amount:</th>
              <th>{{ bill().total | number:'1.2-2' }} MAD</th>
            </tr>
          </tfoot>
        </table>
      </div>
    </div>
  `
})
export class BillDetailsComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  bill = signal<any>(null);

  ngOnInit(): void {
    const billId = Number(this.route.snapshot.paramMap.get('billId'));
    this.http.get<any>(`http://localhost:8888/BILLING-SERVICE/fullBill/${billId}`)
      .subscribe(data => this.bill.set(data));
  }
}
