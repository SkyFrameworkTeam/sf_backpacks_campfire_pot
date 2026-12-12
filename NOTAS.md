# sf_backpacks_campfire_pot — "Sophisticated Backpacks: Campfire Pot"

Idea nº 4 de RECOMENDACIONES.md, elegida por el usuario el 2026-11-08.

## Qué hace
Mejora con pestaña "Olla": la olla de campamento de Cobblemon 1.7.3 dentro de la mochila. Rejilla 3x3, 3 huecos de sazón
y resultado, con **las recetas reales de Cobblemon** (`cobblemon:cooking_pot` y `cobblemon:cooking_pot_shapeless`):
Poké Puffs, zumos de apricorn, Poké Bait, medicinas, sopas, etc. Cocina mientras llevas la mochila en el inventario.
Una por mochila. Receta: ` P ` / `IUI` / ` C ` (P cualquier olla de Cobblemon `#cobblemon:campfire_pots`,
I lingote de hierro, U base de mejora de Backpacks, C hoguera).

## Fidelidad con la olla de Cobblemon (leída de CampfireBlockEntity)
- Mismas ranuras (0 resultado, 1-9 rejilla, 10-12 sazón) y mismo orden de búsqueda (primero con forma, luego sin forma).
- Sazón: solo se usan los ítems del tag de sazón de la receta y se aplican con `applySeasoning` (efectos de cebo, colores,
  sabores, nutrición...). La ranura de sazón solo acepta ítems de ese tag, igual que SeasoningSlot.
- Tiempo: 200 de progreso a +2 por tick = 5 s por tanda (multiplicable en la config).
- Al terminar: se gasta 1 de cada ingrediente y los sazones que la receta consume (seasoningProcessors). Los restos
  (botellas, cuencos, cubos) vuelven a un hueco libre de la rejilla o, si no cabe, caen al suelo.
- Diferencia buscada: no hay tapa ni fuego; cocina sola mientras haya receta válida y sitio en el resultado.

## Config `config/sf_backpacks_campfire_pot.json`
`speedMultiplier` (1.0).

## Pruebas
- NeoForge (dev) y **Fabric de producción** (servidor con tus versiones de CobbleTaka): receta Poké Bait reconocida,
  sazón aceptado/rechazado según el tag, 4 Poké Bait con `bait_effects` + `food_colour` aplicados, 1 baya gastada,
  botella vacía devuelta a la rejilla; en un cofre de Storage cocina solo un Antídoto. Todo OK.
- La pestaña no se ha visto con un cliente real (marcos y barra dibujados a mano).

## Prueba de cliente (2026-11-08)
Cliente NeoForge automatizado (`sf_mods/_neoforge_clienttest`): abre la pantalla/pestaña, mueve el ratón y saca capturas. Revisado a ojo: se dibuja bien. Corregido tras verlo: la pestaña medía 130 de ancho y se salía de la pantalla con ventanas pequeñas; ahora 82 (sazones en fila debajo de la rejilla).
