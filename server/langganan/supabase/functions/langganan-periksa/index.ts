import { lingkungan, periksa } from '../_shared/alur.ts';

const l = lingkungan((n) => Deno.env.get(n));
Deno.serve((req) => periksa(req, l));
