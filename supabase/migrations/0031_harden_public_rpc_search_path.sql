-- Security hardening for authenticated KHERJA RPCs.
-- Remove execution inherited by anonymous callers from SECURITY DEFINER functions.
-- Authenticated clients retain access; server-only functions remain server-only.
DO $$
DECLARE
  v_signature regprocedure;
BEGIN
  FOR v_signature IN
    SELECT p.oid::regprocedure
    FROM pg_proc p
    JOIN pg_namespace n ON n.oid = p.pronamespace
    WHERE n.nspname = 'public'
      AND p.prosecdef
      AND has_function_privilege('anon', p.oid, 'EXECUTE')
  LOOP
    EXECUTE format('REVOKE EXECUTE ON FUNCTION %s FROM PUBLIC, anon', v_signature);
    EXECUTE format('GRANT EXECUTE ON FUNCTION %s TO authenticated', v_signature);
  END LOOP;
END;
$$;

-- Pin the search_path for the seven public helpers flagged by the Supabase advisor.
-- These functions use public objects explicitly or resolve their own objects in public.
ALTER FUNCTION public.protect_profile_fields() SET search_path = public, pg_temp;
ALTER FUNCTION public.validate_pricing(jsonb) SET search_path = public, pg_temp;
ALTER FUNCTION public.commission_for(jsonb, text, integer) SET search_path = public, pg_temp;
ALTER FUNCTION public.compute_fare(jsonb, numeric, text, text, timestamptz, numeric) SET search_path = public, pg_temp;
ALTER FUNCTION public.haversine_km(double precision, double precision, double precision, double precision) SET search_path = public, pg_temp;
ALTER FUNCTION public.trusted_distance(numeric, double precision, double precision, double precision, double precision) SET search_path = public, pg_temp;
ALTER FUNCTION public.required_driver_documents() SET search_path = public, pg_temp;
