SELECT pg_catalog.setval('public.acessorio_idmh_seq', 25, false);
SELECT pg_catalog.setval('public.boneca_idmh_seq', 391, true);
SELECT pg_catalog.setval('public.oferta_idmh_seq', 22, false);
SELECT pg_catalog.setval('public.coleca_idmh_seq', 189, true);
SELECT pg_catalog.setval('public.obra_idmh_seq', 68, true);
SELECT pg_catalog.setval('public.personagem_idmh_seq', 39, true);

ALTER TABLE ONLY public.acessorio_oferta
    ADD CONSTRAINT acessorio_oferta_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.acessorio
    ADD CONSTRAINT acessorio_pkey PRIMARY KEY (idmh);

ALTER TABLE ONLY public.boneca_oferta
    ADD CONSTRAINT boneca_oferta_pkey PRIMARY KEY (id);

ALTER TABLE ONLY public.boneca_personagem
    ADD CONSTRAINT boneca_personagem_pkey PRIMARY KEY (boneca_idmh, personagem_idmh);

ALTER TABLE ONLY public.boneca
    ADD CONSTRAINT boneca_pkey PRIMARY KEY (idmh);

ALTER TABLE ONLY public.oferta
    ADD CONSTRAINT oferta_pkey PRIMARY KEY (idmh);

ALTER TABLE ONLY public.colecao_obra
    ADD CONSTRAINT coleca_obra_pkey PRIMARY KEY (colecao_idmh, obra_idmh);

ALTER TABLE ONLY public.colecao
    ADD CONSTRAINT coleca_pkey PRIMARY KEY (idmh);

ALTER TABLE ONLY public.obra
    ADD CONSTRAINT obra_pkey PRIMARY KEY (idmh);

ALTER TABLE ONLY public.personagem
    ADD CONSTRAINT personagem_pkey PRIMARY KEY (idmh);

ALTER TABLE ONLY public.acessorio_oferta
    ADD CONSTRAINT acessorio_oferta_acessorio_id_fkey FOREIGN KEY (acessorio_idmh) REFERENCES public.acessorio(idmh) ON DELETE CASCADE;

ALTER TABLE ONLY public.acessorio_oferta
    ADD CONSTRAINT acessorio_oferta_oferta_id_fkey FOREIGN KEY (oferta_idmh) REFERENCES public.oferta(idmh) ON DELETE CASCADE;

ALTER TABLE ONLY public.acessorio_oferta
    ADD CONSTRAINT acessorio_oferta_conservacao_check CHECK (conservacao >= 0 AND conservacao <= 1);

ALTER TABLE ONLY public.boneca_oferta
    ADD CONSTRAINT boneca_oferta_boneca_id_fkey FOREIGN KEY (boneca_idmh) REFERENCES public.boneca(idmh) ON DELETE CASCADE;

ALTER TABLE ONLY public.boneca_oferta
    ADD CONSTRAINT boneca_oferta_oferta_id_fkey FOREIGN KEY (oferta_idmh) REFERENCES public.oferta(idmh) ON DELETE CASCADE;

ALTER TABLE ONLY public.boneca_oferta
    ADD CONSTRAINT boneca_oferta_conservacao_check CHECK (conservacao >= 0 AND conservacao <= 1);

ALTER TABLE ONLY public.boneca_personagem
    ADD CONSTRAINT boneca_personagem_boneca_id_fkey FOREIGN KEY (boneca_idmh) REFERENCES public.boneca(idmh);

ALTER TABLE ONLY public.boneca_personagem
    ADD CONSTRAINT boneca_personagem_personagem_id_fkey FOREIGN KEY (personagem_idmh) REFERENCES public.personagem(idmh);

ALTER TABLE ONLY public.acessorio
    ADD CONSTRAINT fk_acessorio_boneca FOREIGN KEY (boneca_idmh) REFERENCES public.boneca(idmh);

ALTER TABLE ONLY public.boneca
    ADD CONSTRAINT fk_boneca_coleca FOREIGN KEY (colecao_idmh) REFERENCES public.colecao(idmh);

ALTER TABLE ONLY public.colecao_obra
    ADD CONSTRAINT coleca_obra_coleca_id_fkey FOREIGN KEY (colecao_idmh) REFERENCES public.colecao(idmh) ON DELETE CASCADE;

ALTER TABLE ONLY public.colecao_obra
    ADD CONSTRAINT coleca_obra_obra_id_fkey FOREIGN KEY (obra_idmh) REFERENCES public.obra(idmh) ON DELETE CASCADE;
