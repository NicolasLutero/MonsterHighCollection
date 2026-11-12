ALTER TABLE public.boneca
    ADD COLUMN IF NOT EXISTS variacao_7_dias numeric(12,2);

ALTER TABLE public.acessorio
    ADD COLUMN IF NOT EXISTS variacao_7_dias numeric(12,2);

ALTER TABLE public.oferta
    ADD COLUMN IF NOT EXISTS variacao_7_dias numeric(12,2);
