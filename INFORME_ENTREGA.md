# Informe de entrega — Préstamo y reserva de equipos de laboratorio

**Materia:** Programación Funcional · **Docente:** Ing. Pachay Espinoza Anthony Abrahan
**Unidad 5 — Proyecto de equipo · GRUPO 05**

> Este archivo reúne los datos que pide la consigna para el PDF de entrega
> (enlaces al repositorio y al video y evidencia de contribuciones) y la nota de
> uso responsable de IA. Los campos entre corchetes deben completarse antes de
> entregar.

## 1. Integrantes del Grupo 05

- Marisa Eliana Matias Alcivar
- Joseph Anthony Gonzalez Perero
- Joarkel Kenneth Orrala Clemente
- Daywin Joan Salvatierra Comanicho

## 2. Enlaces

- **Repositorio:** [URL del repositorio en GitHub]
- **Video:** [URL del video]

## 3. Evidencia de contribuciones individuales

Distribución del trabajo por módulo (ajústenla a lo que hizo realmente cada
integrante y respáldenla con los commits de cada autor en GitHub):

| Integrante | Aporte principal |
|------------|------------------|
| [Integrante 1] | Núcleo funcional (dominio): `Periodo`, `MaquinaEstados`, `ReglasReserva` y sus pruebas unitarias |
| [Integrante 2] | Capa de aplicación: casos de uso `SolicitudService`/`CatalogoService`, puertos y pruebas con fakes |
| [Integrante 3] | Adaptadores: persistencia JPA + PostgreSQL, seguridad (Spring Security, CSRF, PasswordEncoder) y pruebas de integración |
| [Integrante 4] | Frontend React + TypeScript (catálogo, solicitudes, panel del laboratorista) y documentación |

> Como evidencia verificable, incluyan en el video y/o en el PDF una captura del
> historial de commits por autor (`git shortlog -sne` o la pestaña *Contributors*
> de GitHub).

## 4. Nota breve sobre uso responsable de IA

En el desarrollo se usó un asistente de IA como apoyo para generar el andamiaje
inicial del proyecto (estructura hexagonal, configuración de Spring Security y
plantillas de pruebas) y para resolver dudas puntuales de sintaxis. Todo el
código fue revisado y verificado por el equipo: se compiló el backend, se
ejecutaron las pruebas unitarias y de casos de uso, y se probó el flujo completo
de reserva, aprobación, entrega y devolución. Las decisiones de diseño (reglas
de negocio, estados válidos, separación núcleo/infraestructura) se discutieron y
validaron contra lo visto en la Unidad 5 (Functional Core / Imperative Shell,
funciones puras e inmutabilidad). No se usaron datos reales: las cuentas y los
equipos son sintéticos. El equipo asume la autoría y comprende cada parte del
código entregado.

## 5. Checklist de entrega

- [ ] Crear el repositorio en GitHub y subir el proyecto (ver pasos en el README).
- [ ] Completar el enlace del repositorio y del video en este informe y en el PDF.
- [ ] Grabar el video donde participe cada integrante explicando su aporte.
- [ ] Generar el PDF con la portada UPSE a partir de la plantilla oficial.
- [ ] Adjuntar o enlazar `requisitos-proyecto.md` junto con los demás productos.
- [ ] Verificar `mvn verify` con Docker encendido (pruebas de integración).
