import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
  selector: 'app-bills',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h3>Bills for Customer #{{ customerId }}</h3>
    <table class="table table-bordered mt-3" *ngIf="bills()">
      <thead>
        <tr><th>Bill ID</th><th>Billing Date</th><th>Actions</th></tr>
      </thead>
      <tbody>
        <tr *ngFor="let b of bills()">
          <td>{{ b.id }}</td>
          <td>{{ b.billingDate | date:'medium' }}</td>
          <td>
            <button class="btn btn-sm btn-success" (click)="viewDetails(b.id)">Bill Details</button>
          </td>
        </tr>
      </tbody>
    </table>
  `
})
export class BillsComponent implements OnInit {
  private http = inject(HttpClient);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  customerId!: number;
  bills = signal<any[]>([]);

  ngOnInit(): void {
    this.customerId = Number(this.route.snapshot.paramMap.get('customerId'));
    this.http.get<any>(`http://localhost:8888/BILLING-SERVICE/bills/search/byCustomerId?customerId=${this.customerId}`)
      .subscribe(data => this.bills.set(data._embedded?.bills || []));
  }

  viewDetails(billId: number): void {
    this.router.navigate(['/bill-details', billId]);
  }
}
