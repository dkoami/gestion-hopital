import {
  ApplicationConfig,
  PLATFORM_ID,
  inject,
  provideBrowserGlobalErrorListeners
} from '@angular/core';
import { isPlatformBrowser } from '@angular/common';
import { provideRouter } from '@angular/router';
import {
  HttpInterceptorFn,
  provideHttpClient,
  withFetch,
  withInterceptors
} from '@angular/common/http';
import {
  provideKeycloak,
  withAutoRefreshToken,
  AutoRefreshTokenService,
  UserActivityService,
  createInterceptorCondition,
  IncludeBearerTokenCondition,
  INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
  includeBearerTokenInterceptor
} from 'keycloak-angular';

import { routes } from './app.routes';

const isBrowser = typeof window !== 'undefined';

const localhostCondition =
  createInterceptorCondition<IncludeBearerTokenCondition>({
    urlPattern: /^http:\/\/localhost:6060\/api\/.*$/i,
    bearerPrefix: 'Bearer'
  });

// Intercepteur qui n'ajoute le token que dans le navigateur
// (Keycloak n'existe pas côté serveur / SSR)
const safeBearerInterceptor: HttpInterceptorFn = (req, next) => {
  if (!isPlatformBrowser(inject(PLATFORM_ID))) {
    return next(req);
  }
  return includeBearerTokenInterceptor(req, next);
};

export const appConfig: ApplicationConfig = {
  providers: [
    ...(isBrowser
      ? [
          provideKeycloak({
            config: {
              url: 'http://localhost:8080',
              realm: 'chp-kougnoyou',
              clientId: 'chp-client-ang'
            },
            initOptions: {
              onLoad: 'login-required',
              pkceMethod: 'S256',
              checkLoginIframe: false
            },
            features: [
              withAutoRefreshToken({
                onInactivityTimeout: 'logout',
                sessionTimeout: 300000
              })
            ],
            providers: [
              AutoRefreshTokenService,
              UserActivityService
            ]
          })
        ]
      : []),

    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),

    provideHttpClient(
      withFetch(),
      withInterceptors([safeBearerInterceptor])
    ),

    {
      provide: INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
      useValue: [localhostCondition]
    }
  ]
};