import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { ApiService } from '../services/api.service';
import { WindowStats } from '../services/models';

/** Tableau de bord temps réel alimenté par Kafka Streams (fenêtres de 5 secondes). */
@Component({
  selector: 'app-analytics',
  standalone: true,
  imports: [DatePipe, DecimalPipe],
  template: `
  <h2>Analytics temps réel — fenêtres de 5 secondes</h2>
  <div class="kpis">
    <div class="card kpi"><div class="label">Commandes (5 dernières s)</div><div class="value">{{ current?.count ?? 0 }}</div></div>
    <div class="card kpi"><div class="label">Montant (5 dernières s)</div><div class="value">{{ (current?.total ?? 0) | number:'1.2-2' }} DH</div></div>
    <div class="card kpi"><div class="label">Commandes (2 dernières min)</div><div class="value">{{ sumCount() }}</div></div>
  </div>
  <div class="card">
    <h3>Nombre de commandes par fenêtre</h3>
    <div class="chart">
      @for (w of windows; track w.windowStart) {
        <div class="bar-wrap" [title]="(w.windowStart | date:'HH:mm:ss') + ' : ' + w.count + ' commandes'">
          <div class="bar" [style.height.%]="100 * w.count / maxCount()"></div>
          <span>{{ w.windowStart | date:'HH:mm:ss' }}</span>
        </div>
      } @empty { <p>Aucune commande sur les 2 dernières minutes.</p> }
    </div>
  </div>
  <div class="card">
    <table>
      <tr><th>Début</th><th>Fin</th><th>Nombre</th><th>Total (DH)</th></tr>
      @for (w of windows.slice().reverse(); track w.windowStart) {
        <tr><td>{{ w.windowStart | date:'HH:mm:ss' }}</td><td>{{ w.windowEnd | date:'HH:mm:ss' }}</td>
          <td>{{ w.count }}</td><td>{{ w.total | number:'1.2-2' }}</td></tr>
      }
    </table>
  </div>`,
  styles: [`
    .kpis { display: flex; gap: 16px; flex-wrap: wrap; }
    .kpi { flex: 1; min-width: 180px; }
    .label { color: #6b7a90; font-size: 13px; }
    .value { font-size: 28px; font-weight: 700; color: #1f3a5f; }
    .chart { display: flex; align-items: flex-end; gap: 6px; height: 220px; overflow-x: auto; }
    .bar-wrap { display: flex; flex-direction: column; align-items: center; justify-content: flex-end; height: 100%; min-width: 46px; }
    .bar { width: 28px; background: #2d6cdf; border-radius: 3px 3px 0 0; min-height: 2px; }
    .bar-wrap span { font-size: 10px; color: #6b7a90; margin-top: 4px; }
  `]
})
export class AnalyticsComponent implements OnInit, OnDestroy {
  private api = inject(ApiService);
  windows: WindowStats[] = [];
  current?: WindowStats;
  private timer?: any;

  ngOnInit() { this.refresh(); this.timer = setInterval(() => this.refresh(), 1000); }
  ngOnDestroy() { clearInterval(this.timer); }

  refresh() {
    this.api.getStats(120).subscribe(w => {
      this.windows = w;
      const now = Date.now();
      this.current = w.find(x => x.windowStart <= now && now < x.windowEnd);
    });
  }
  maxCount() { return Math.max(1, ...this.windows.map(w => w.count)); }
  sumCount() { return this.windows.reduce((s, w) => s + w.count, 0); }
}
