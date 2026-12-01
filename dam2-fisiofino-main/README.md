## Millora opcional: model relacional

He escollit l'opció de proposar una millora del model de la base de dades.

Actualment, un pacient només pot tenir un registre per cada malaltia. Això no permet guardar diferents episodis de la mateixa malaltia.

Per solucionar-ho, proposo afegir aquests camps a la taula `patient_disease`:

- `id_patient_disease`: identificador únic de cada episodi.
- `start_date`: data d'inici.
- `end_date`: data de finalització.

D'aquesta manera, podríem guardar les recaigudes i tenir un historial mèdic més complet.

Aquesta millora és una proposta i no s'ha implementat al codi.
