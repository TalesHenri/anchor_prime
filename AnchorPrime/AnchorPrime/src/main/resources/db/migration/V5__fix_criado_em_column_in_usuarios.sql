-- 1) Se a coluna correto "criado_em" não existir, cria.
ALTER TABLE usuarios
    ADD COLUMN IF NOT EXISTS criado_em TIMESTAMP NOT NULL DEFAULT NOW();

-- 2) Se existir uma coluna com espaço "criado em", renomeia para criado_em.
DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'usuarios'
          AND column_name = 'criado em'
    ) THEN
ALTER TABLE usuarios RENAME COLUMN "criado em" TO criado_em;
END IF;
END $$;



