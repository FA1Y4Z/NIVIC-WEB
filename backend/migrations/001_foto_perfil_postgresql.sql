-- Execute este arquivo no SQL Editor do Supabase (PostgreSQL).
-- A coluna armazena a imagem em Data URL (base64), vinculada ao usuário.
ALTER TABLE public.usuarios
ADD COLUMN IF NOT EXISTS foto_perfil TEXT;
