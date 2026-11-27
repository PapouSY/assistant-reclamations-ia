import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type Gravite = 'FAIBLE' | 'MOYENNE' | 'ELEVEE' | 'CRITIQUE';

export interface Reclamation {
  id: number;
  recueLe: string;
  auteur: string;
  texte: string;
  categorie: string;
  gravite: Gravite;
  sentiment: string;
  resume: string;
  reponseProposee: string;
  actionSuivante: string;
  numeroContrat: string | null;
  echeanceAccuseReception: string;
  echeanceReponse: string;
  moteur: 'claude' | 'regles';
  motsCles: string;
  outilsUtilises: string;
}

export interface Exemple { titre: string; auteur: string; texte: string; }
export interface Statut { moteur: string; modele: string; }

@Injectable({ providedIn: 'root' })
export class ReclamationsService {
  private readonly http = inject(HttpClient);

  statut(): Observable<Statut> { return this.http.get<Statut>('/api/statut'); }
  exemples(): Observable<Exemple[]> { return this.http.get<Exemple[]>('/api/exemples'); }
  lister(): Observable<Reclamation[]> { return this.http.get<Reclamation[]>('/api/reclamations'); }
  analyser(auteur: string, texte: string): Observable<Reclamation> {
    return this.http.post<Reclamation>('/api/reclamations', { auteur, texte });
  }
}
