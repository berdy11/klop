import { baca, lingkungan } from '../_shared/alur.ts';

const l = lingkungan((n) => Deno.env.get(n));
Deno.serve((req) => baca(req, l));
