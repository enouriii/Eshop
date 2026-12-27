import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, ParamMap, Router, RouterLink } from '@angular/router';
import { BehaviorSubject, catchError, combineLatest, map, of, switchMap, tap } from 'rxjs';
import { Categorie } from '../../core/models/categorie.model';
import { PageReponse } from '../../core/models/page.model';
import { Produit } from '../../core/models/produit.model';
import { CategorieService } from '../../core/services/categorie.service';
import { ProduitService } from '../../core/services/produit.service';
import { messageDepuisErreur } from '../../core/utils/erreurs.util';
import { messageValidation } from '../../core/utils/validation.util';
import { Pagination } from '../../shared/pagination/pagination';
import { urlImage } from '../../core/utils/image.util';
import { BoutonFavori } from '../../shared/bouton-favori/bouton-favori';


const TRIS = [
  { valeur: 'id,desc', libelle: 'Nouveautés' },
  { valeur: 'prix,asc', libelle: 'Prix croissant' },
  { valeur: 'prix,desc', libelle: 'Prix décroissant' },
  { valeur: 'nom,asc', libelle: 'Nom (A à Z)' },
] as const;

const TRI_DEFAUT: string = 'id,desc';
const TAILLE_PAGE = 12;
const LONGUEUR_MAX_RECHERCHE = 100;

interface Criteres {
  q: string;
  categorieId: number | null;
  prixMin: number | null;
  prixMax: number | null;
  tri: string;
  page: number;
}

const CRITERES_PAR_DEFAUT: Criteres = {
  q: '',
  categorieId: null,
  prixMin: null,
  prixMax: null,
  tri: TRI_DEFAUT,
  page: 0,
};

type Reponse =
  | { page: PageReponse<Produit>; erreur: null }
  | { page: null; erreur: string };

function entierPositif(valeur: string | null): number | null {
  return valeur !== null && /^[1-9]\d{0,9}$/.test(valeur) ? Number(valeur) : null;
}

function montant(valeur: string | null): number | null {
  if (valeur === null || valeur.trim() === '') return null;
  const nombre = Number(valeur);
  return Number.isFinite(nombre) && nombre >= 0 ? nombre : null;
}

// Chaque valeur de l'adresse est validée : une valeur invalide est simplement ignorée
function lireCriteres(params: ParamMap): Criteres {
  const page = params.get('page');
  return {
    q: (params.get('q') ?? '').trim().slice(0, LONGUEUR_MAX_RECHERCHE),
    categorieId: entierPositif(params.get('categorie')),
    prixMin: montant(params.get('prixMin')),
    prixMax: montant(params.get('prixMax')),
    tri: TRIS.find((t) => t.valeur === params.get('tri'))?.valeur ?? TRI_DEFAUT,
    page: page !== null && /^\d{1,6}$/.test(page) ? Number(page) : 0,
  };
}

const prixCoherents: ValidatorFn = (groupe): ValidationErrors | null => {
  const min = groupe.get('prixMin')?.value;
  const max = groupe.get('prixMax')?.value;
  return min != null && max != null && min > max ? { prixIncoherents: true } : null;
};

@Component({
  selector: 'app-produits',
  imports: [DecimalPipe, RouterLink, ReactiveFormsModule, Pagination, BoutonFavori],
  templateUrl: './produits.html',
  styleUrl: './produits.css',
})
export class Produits {
  private readonly produitService = inject(ProduitService);
  private readonly categorieService = inject(CategorieService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly relance = new BehaviorSubject<void>(undefined);

  protected readonly message = messageValidation;
  protected readonly tris = TRIS;
  protected readonly longueurMax = LONGUEUR_MAX_RECHERCHE;

  readonly form = this.fb.group(
    {
      q: ['', [Validators.maxLength(LONGUEUR_MAX_RECHERCHE)]],
      categorieId: this.fb.control<number | null>(null),
      prixMin: this.fb.control<number | null>(null, [Validators.min(0)]),
      prixMax: this.fb.control<number | null>(null, [Validators.min(0)]),
      tri: [TRI_DEFAUT],
    },
    { validators: [prixCoherents] },
  );

  readonly criteres = signal<Criteres>(CRITERES_PAR_DEFAUT);
  readonly produits = signal<Produit[]>([]);
  readonly total = signal(0);
  readonly totalPages = signal(0);
  readonly chargement = signal(true);
  readonly erreur = signal<string | null>(null);
  readonly categories = signal<Categorie[]>([]);
  readonly imagesEnErreur = signal<number[]>([]);

  /** Une recherche ou un filtre est en cours (le tri ne compte pas). */
  readonly rechercheActive = computed(() => {
    const c = this.criteres();
    return c.q !== '' || c.categorieId !== null || c.prixMin !== null || c.prixMax !== null;
  });
  /** Le bouton « Réinitialiser » s'affiche dès que quelque chose diffère de l'état initial. */
  readonly modifie = computed(() => this.rechercheActive() || this.criteres().tri !== TRI_DEFAUT);

  constructor() {
    // Liste déroulante : si le chargement échoue, la page reste utilisable sans ce filtre
    this.categorieService
      .lister()
      .pipe(
        catchError(() => of<Categorie[]>([])),
        takeUntilDestroyed(),
      )
      .subscribe((liste) => this.categories.set(liste));

    // La catégorie et le tri s'appliquent dès qu'on les change
    this.form.controls.categorieId.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.appliquer());
    this.form.controls.tri.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.appliquer());

    // L'adresse (ou « Réessayer ») déclenche le chargement
    combineLatest([this.route.queryParamMap.pipe(map((p) => lireCriteres(p))), this.relance])
      .pipe(
        map(([criteres]) => criteres),
        tap((criteres) => {
          this.criteres.set(criteres);
          this.form.patchValue(
            {
              q: criteres.q,
              categorieId: criteres.categorieId,
              prixMin: criteres.prixMin,
              prixMax: criteres.prixMax,
              tri: criteres.tri,
            },
            { emitEvent: false },
          );
          this.chargement.set(true);
          this.erreur.set(null);
        }),
        switchMap((c) =>
          this.produitService
            .lister({
              page: c.page,
              taille: TAILLE_PAGE,
              tri: c.tri,
              motCle: c.q || undefined,
              categorieId: c.categorieId ?? undefined,
              prixMin: c.prixMin ?? undefined,
              prixMax: c.prixMax ?? undefined,
            })
            .pipe(
              map((page): Reponse => ({ page, erreur: null })),
              catchError((e: unknown) =>
                of<Reponse>({
                  page: null,
                  erreur: messageDepuisErreur(e, 'Le chargement du catalogue a échoué.'),
                }),
              ),
            ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((reponse) => this.afficher(reponse));
  }

  /** Lance la recherche avec les valeurs du formulaire (retour à la première page). */
  appliquer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.naviguer({
      q: v.q.trim(),
      categorieId: v.categorieId,
      prixMin: v.prixMin,
      prixMax: v.prixMax,
      tri: v.tri,
      page: 0,
    });
  }

  aller(page: number): void {
    this.naviguer({ ...this.criteres(), page });
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  reinitialiser(): void {
    this.naviguer(CRITERES_PAR_DEFAUT);
  }

  reessayer(): void {
    this.relance.next();
  }

  sourceImage(produit: Produit): string | null {
    return this.imagesEnErreur().includes(produit.id) ? null : urlImage(produit.imageUrl);
  }

  marquerImageEnErreur(id: number): void {
    this.imagesEnErreur.update((liste) => [...liste, id]);
  }

  private afficher(reponse: Reponse): void {
    if (reponse.page === null) {
      this.produits.set([]);
      this.total.set(0);
      this.totalPages.set(0);
      this.erreur.set(reponse.erreur);
      this.chargement.set(false);
      return;
    }

    const page = reponse.page;

    // Page hors limites (ex. ?page=99) : on bascule sur la dernière page existante
    if (page.contenu.length === 0 && page.totalElements > 0 && this.criteres().page > 0) {
      this.naviguer({ ...this.criteres(), page: Math.max(page.totalPages - 1, 0) }, true);
      return;
    }

    this.produits.set(page.contenu);
    this.total.set(page.totalElements);
    this.totalPages.set(page.totalPages);
    this.imagesEnErreur.set([]);
    this.chargement.set(false);
  }

  // On n'écrit dans l'adresse que ce qui diffère de l'état par défaut
  private naviguer(c: Criteres, remplacer = false): void {
    const queryParams: Record<string, string | number> = {};
    if (c.q) queryParams['q'] = c.q;
    if (c.categorieId !== null) queryParams['categorie'] = c.categorieId;
    if (c.prixMin !== null) queryParams['prixMin'] = c.prixMin;
    if (c.prixMax !== null) queryParams['prixMax'] = c.prixMax;
    if (c.tri !== TRI_DEFAUT) queryParams['tri'] = c.tri;
    if (c.page > 0) queryParams['page'] = c.page;

    this.router.navigate([], { relativeTo: this.route, queryParams, replaceUrl: remplacer });
  }
}