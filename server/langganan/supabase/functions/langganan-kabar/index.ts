import { kabar, lingkungan } from '../_shared/alur.ts';

const l = lingkungan((n) => Deno.env.get(n));
Deno.serve((req) => kabar(req, l));
