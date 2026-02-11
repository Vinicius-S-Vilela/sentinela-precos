import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const token = authService.getToken();

  // 👇 LOG DE DEPURAÇÃO (Remover depois que funcionar)
  console.log('Interceptando:', req.url);
  console.log('Token encontrado?', token);

  if (token) {
    const cloned = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });
    // 👇 Confirma se o cabeçalho foi adicionado
    console.log('Token adicionado ao Header Authorization!'); 
    return next(cloned);
  } else {
    console.warn('⚠️ Requisição feita SEM TOKEN (Usuário deslogado ou erro no Storage)');
  }

  return next(req);
};