import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h3>Customers</h3>
    <table class="table table-striped mt-3" *ngIf="customers()">
      <thead>
        <tr><th>ID</th><th>Name</th><th>Email</th><th>Actions</th></tr>
      </thead>
      <tbody>
        <tr *ngFor="let c of customers()">
          <td>{{ c.id }}</td>
          <td>{{ c.name }}</td>
          <td>{{ c.email }}</td>
          <td>
            <button class="btn btn-sm btn-primary" (click)="viewBills(c.id)">Bills</button>
          </td>
        </tr>
      </tbody>
    </table>
  `
})
export class CustomersComponent implements OnInit {
  private http = inject(HttpClient);
  private router = inject(Router);
  customers = signal<any[]>([]);

  ngOnInit(): void {
    this.http.get<any>('http://localhost:8888/CUSTOMER-SERVICE/customers')
      .subscribe(data => this.customers.set(data._embedded?.customers || []));
  }

  viewBills(customerId: number): void {
    this.router.navigate(['/bills', customerId]);
  }
}
