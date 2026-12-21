import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { messageDepuisErreur } from '../../../core/utils/erreurs.util';
import { messageValidation } from '../../../core/utils/validation.util';

@Component({
  selector: 'app-connexion',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './connexion.html',
  styleUrl: './connexion.css',
})
export class Connexion {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);

  protected readonly message = messageValidation;

  readonly form = this.fb.group({
    email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
    motDePasse: ['', [Validators.required]],
  });

  readonly enCours = signal(false);
  readonly erreur = signal<string | null>(null);
  readonly sessionExpiree = this.route.snapshot.queryParamMap.get('session') === 'expiree';

  constructor() {
    if (this.auth.estConnecte()) {
      this.router.navigateByUrl('/');
    }
  }

  soumettre(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enCours.set(true);
    this.erreur.set(null);

    this.auth.connecter(this.form.getRawValue()).subscribe({
      next: () => this.router.navigateByUrl(this.destination()),
      error: (e) => {
        this.erreur.set(messageDepuisErreur(e, 'La connexion a échoué. Veuillez réessayer.'));
        this.form.controls.motDePasse.reset();
        this.enCours.set(false);
      },
    });
  }

    // Page demandée avant la connexion (adresses externes refusées), sinon l'espace du rôle
  private destination(): string {
    const cible = this.route.snapshot.queryParamMap.get('returnUrl');
    if (cible && cible.startsWith('/') && !cible.startsWith('//')) {
      return cible;
    }
    switch (this.auth.role()) {
      case 'ADMIN':
        return '/admin';
      case 'LIVREUR':
        return '/livreur';
      default:
        return '/';
    }
  }
}