import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Exemple, Reclamation, ReclamationsService, Statut } from './reclamations.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [FormsModule, DatePipe],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
})
export class AppComponent implements OnInit {
  private readonly api = inject(ReclamationsService);

  readonly statut = signal<Statut | null>(null);
  readonly exemples = signal<Exemple[]>([]);
  readonly historique = signal<Reclamation[]>([]);
  readonly resultat = signal<Reclamation | null>(null);
  readonly enCours = signal(false);
  readonly erreur = signal('');
  readonly critiques = computed(() => this.historique().filter(r => r.gravite === 'CRITIQUE' || r.gravite === 'ELEVEE').length);

  auteur = '';
  texte = '';

  readonly libelles: Record<string, string> = {
    SINISTRE_AUTO: 'Sinistre auto', SINISTRE_HABITATION: 'Sinistre habitation', SANTE_REMBOURSEMENT: 'Remboursement santé',
    COTISATION_FACTURATION: 'Cotisation', RESILIATION: 'Résiliation', QUALITE_SERVICE: 'Qualité de service', AUTRE: 'Autre',
    FAIBLE: 'Faible', MOYENNE: 'Moyenne', ELEVEE: 'Élevée', CRITIQUE: 'Critique',
    POSITIF: 'Positif', NEUTRE: 'Neutre', MECONTENT: 'Mécontent', TRES_MECONTENT: 'Très mécontent',
  };

  ngOnInit(): void {
    this.api.statut().subscribe({ next: s => this.statut.set(s), error: () => this.erreur.set('API injoignable : lancez le backend (port 8080).') });
    this.api.exemples().subscribe(e => this.exemples.set(e));
    this.rafraichir();
  }

  choisir(e: Exemple): void { this.auteur = e.auteur; this.texte = e.texte; this.resultat.set(null); }

  analyser(): void {
    if (this.texte.trim().length < 20) { this.erreur.set('Décrivez la réclamation (20 caractères au moins).'); return; }
    this.erreur.set(''); this.enCours.set(true); this.resultat.set(null);
    this.api.analyser(this.auteur, this.texte).subscribe({
      next: r => { this.resultat.set(r); this.enCours.set(false); this.rafraichir(); },
      error: () => { this.erreur.set('L’analyse a échoué. Réessayez.'); this.enCours.set(false); },
    });
  }

  copier(texte: string): void { navigator.clipboard?.writeText(texte); }

  outils(r: Reclamation): string[] { return r.outilsUtilises ? r.outilsUtilises.split(', ') : []; }

  private rafraichir(): void { this.api.lister().subscribe(l => this.historique.set(l)); }
}
