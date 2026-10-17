CREATE TABLE public.acessorio (
    idmh integer NOT NULL,
    nome character varying(255) NOT NULL,
    boneca_idmh integer CONSTRAINT acessorio_boneca_not_null NOT NULL,
    valor_estimado numeric(10,2)
);

CREATE TABLE public.acessorio_oferta (
    acessorio_idmh integer CONSTRAINT acessorio_oferta_acessorio_id_not_null NOT NULL,
    oferta_idmh integer CONSTRAINT acessorio_oferta_oferta_id_not_null NOT NULL
);

CREATE TABLE public.boneca (
    idmh integer NOT NULL,
    nome character varying(255) NOT NULL,
    colecao_idmh integer CONSTRAINT boneca_coleca_not_null NOT NULL,
    valor_estimado numeric(10,2)
);

CREATE TABLE public.boneca_oferta (
    boneca_idmh integer CONSTRAINT boneca_oferta_boneca_id_not_null NOT NULL,
    oferta_idmh integer CONSTRAINT boneca_oferta_oferta_id_not_null NOT NULL
);

CREATE TABLE public.boneca_personagem (
    boneca_idmh integer CONSTRAINT boneca_personagem_boneca_id_not_null NOT NULL,
    personagem_idmh integer CONSTRAINT boneca_personagem_personagem_id_not_null NOT NULL
);

CREATE TABLE public.colecao (
    idmh integer CONSTRAINT coleca_idmh_not_null NOT NULL,
    geracao integer CONSTRAINT coleca_geracao_not_null NOT NULL,
    nome character varying(255) CONSTRAINT coleca_nome_not_null NOT NULL,
    ano integer CONSTRAINT coleca_ano_not_null NOT NULL
);

CREATE TABLE public.colecao_obra (
    colecao_idmh integer CONSTRAINT coleca_obra_coleca_id_not_null NOT NULL,
    obra_idmh integer CONSTRAINT coleca_obra_obra_id_not_null NOT NULL
);

CREATE TABLE public.oferta (
    idmh integer CONSTRAINT oferta_idmh_not_null NOT NULL,
    valor numeric(12,2) CONSTRAINT oferta_valor_not_null NOT NULL,
    valor_previsto numeric(12,2),
    data timestamp without time zone CONSTRAINT oferta_data_not_null NOT NULL
);

CREATE TABLE public.obra (
    idmh integer NOT NULL,
    titulo character varying(255) NOT NULL,
    ano integer NOT NULL
);

CREATE TABLE public.personagem (
    idmh integer NOT NULL,
    nome character varying(255) NOT NULL
);

CREATE SEQUENCE public.acessorio_idmh_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.boneca_idmh_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.oferta_idmh_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.coleca_idmh_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.obra_idmh_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

CREATE SEQUENCE public.personagem_idmh_seq
    AS integer
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;

ALTER SEQUENCE public.acessorio_idmh_seq OWNED BY public.acessorio.idmh;
ALTER SEQUENCE public.boneca_idmh_seq OWNED BY public.boneca.idmh;
ALTER SEQUENCE public.oferta_idmh_seq OWNED BY public.oferta.idmh;
ALTER SEQUENCE public.coleca_idmh_seq OWNED BY public.colecao.idmh;
ALTER SEQUENCE public.obra_idmh_seq OWNED BY public.obra.idmh;
ALTER SEQUENCE public.personagem_idmh_seq OWNED BY public.personagem.idmh;

ALTER TABLE ONLY public.acessorio ALTER COLUMN idmh SET DEFAULT nextval('public.acessorio_idmh_seq'::regclass);
ALTER TABLE ONLY public.boneca ALTER COLUMN idmh SET DEFAULT nextval('public.boneca_idmh_seq'::regclass);
ALTER TABLE ONLY public.colecao ALTER COLUMN idmh SET DEFAULT nextval('public.coleca_idmh_seq'::regclass);
ALTER TABLE ONLY public.obra ALTER COLUMN idmh SET DEFAULT nextval('public.obra_idmh_seq'::regclass);
ALTER TABLE ONLY public.oferta ALTER COLUMN idmh SET DEFAULT nextval('public.oferta_idmh_seq'::regclass);
ALTER TABLE ONLY public.personagem ALTER COLUMN idmh SET DEFAULT nextval('public.personagem_idmh_seq'::regclass);
