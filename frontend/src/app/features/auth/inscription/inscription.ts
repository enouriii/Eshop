import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { switchMap } from 'rxjs';
import { InscriptionRequete } from '../../../core/models/auth.model';
import { AuthService } from '../../../core/services/auth.service';
import { detailsDepuisErreur, messageDepuisErreur } from '../../../core/utils/erreurs.util';
import { messageValidation } from '../../../core/utils/validation.util';

// Mêmes règles que le backend (InscriptionRequest) : 8 à 72 caractères, une lettre et un chiffre
const REGLE_MOT_DE_PASSE = /^(?=.*[A-Za-z])(?=.*\d).+$/;

const motsDePasseIdentiques: ValidatorFn = (groupe: AbstractControl): ValidationErrors | null => {
  const motDePasse = groupe.get('motDePasse')?.value;
  const confirmation = groupe.get('confirmation')?.value;
  return motDePasse && confirmation && motDePasse !== confirmation ? { nonIdentiques: true } : null;
};

@Component({
  selector: 'app-inscription',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './inscription.html',
  styleUrl: './inscription.css',
})
export class Inscription {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly message = messageValidation;

  readonly form = this.fb.group(
    {
      nom: ['', [Validators.required, Validators.maxLength(100)]],
      prenom: ['', [Validators.required, Validators.maxLength(100)]],
      email: ['', [Validators.required, Validators.email, Validators.maxLength(150)]],
      telephone: ['', [Validators.pattern(/^[0-9+\s()-]{6,20}$/)]],
      motDePasse: [
        '',
        [
          Validators.required,
          Validators.minLength(8),
          Validators.maxLength(72),
          Validators.pattern(REGLE_MOT_DE_PASSE),
        ],
      ],
      confirmation: ['', [Validators.required]],
    },
    { validators: motsDePasseIdentiques },
  );

  readonly enCours = signal(false);
  readonly erreur = signal<string | null>(null);

  constructor() {
    if (this.auth.estConnecte()) {
      this.router.navigateByUrl('/');
    }
  }

  confirmationDifferente(): boolean {
    const champ = this.form.controls.confirmation;
    return this.form.hasError('nonIdentiques') && (champ.touched || champ.dirty);
  }

  soumettre(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const valeurs = this.form.getRawValue();
    const requete: InscriptionRequete = {
      nom: valeurs.nom.trim(),
      prenom: valeurs.prenom.trim(),
      email: valeurs.email.trim(),
      motDePasse: valeurs.motDePasse,
      telephone: valeurs.telephone.trim() || null,
    };

    this.enCours.set(true);
    this.erreur.set(null);

    // Création du compte, puis connexion automatique avec les mêmes identifiants
    this.auth
      .inscrire(requete)
      .pipe(switchMap(() => this.auth.connecter({ email: requete.email, motDePasse: requete.motDePasse })))
      .subscribe({
        next: () => this.router.navigateByUrl('/'),
        error: (e) => this.gererErreur(e),
      });
  }

  private gererErreur(e: unknown): void {
    this.enCours.set(false);
    let affichee = false;

    // Erreurs de validation renvoyées par le serveur : on les place sous le champ concerné
    for (const [champ, texte] of Object.entries(detailsDepuisErreur(e))) {
      const controle = this.form.get(champ);
      if (controle) {
        controle.setErrors({ serveur: texte });
        controle.markAsTouched();
        affichee = true;
      }
    }

    // 409 : e-mail déjà utilisé
    if (e instanceof HttpErrorResponse && e.status === 409) {
      this.form.controls.email.setErrors({ serveur: messageDepuisErreur(e) });
      this.form.controls.email.markAsTouched();
      affichee = true;
    }

    if (!affichee) {
      this.erreur.set(messageDepuisErreur(e, "L'inscription a échoué. Veuillez réessayer."));
    }
  }
}