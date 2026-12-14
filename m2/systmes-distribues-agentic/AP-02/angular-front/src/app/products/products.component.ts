import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule],
  template: `
    <h3>Products Inventory</h3>
    <table class="table table-striped mt-3" *ngIf="products()">
      <thead>
        <tr><th>ID</th><th>Name</th><th>Price</th><th>Quantity</th></tr>
      </thead>
      <tbody>
        <tr *ngFor="let p of products()">
          <td>{{ p.id }}</td>
          <td>{{ p.name }}</td>
          <td>{{ p.price | number:'1.2-2' }} MAD</td>
          <td>{{ p.quantity }}</td>
        </tr>
      </tbody>
    </table>
  `
})
export class ProductsComponent implements OnInit {
  private http = inject(HttpClient);
  products = signal<any[]>([]);

  ngOnInit(): void {
    this.http.get<any>('http://localhost:8888/INVENTORY-SERVICE/products')
      .subscribe(data => this.products.set(data._embedded?.products || []));
  }
}
