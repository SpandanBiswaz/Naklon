-- =============================================================================
-- Naklon — Supabase Postgres Schema
-- =============================================================================
-- Minimal user profile table for Google OAuth sign-in via Supabase Auth.
-- Naklon is local-first: notes and attachments live on-device and optionally
-- sync to the user's own Google Drive (`drive.file` scope). No note contents
-- are ever stored in Supabase.
-- =============================================================================

create table if not exists public.profiles (
    id uuid primary key references auth.users (id) on delete cascade,
    email text not null,
    full_name text,
    avatar_url text,
    marketing_opt_in boolean not null default true,
    created_at timestamptz not null default now()
);

comment on table public.profiles is
    'Minimal profile metadata for Naklon users authenticated via Google OAuth.';

-- Enable Row-Level Security (RLS)
alter table public.profiles enable row level security;

-- Users can only read their own profile
drop policy if exists "Users can view own profile" on public.profiles;
create policy "Users can view own profile"
    on public.profiles
    for select
    using (auth.uid() = id);

-- Users can only update their own profile
drop policy if exists "Users can update own profile" on public.profiles;
create policy "Users can update own profile"
    on public.profiles
    for update
    using (auth.uid() = id)
    with check (auth.uid() = id);

-- Automatic profile creation when a new user signs in with Google
create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
    insert into public.profiles (id, email, full_name, avatar_url)
    values (
        new.id,
        coalesce(new.email, ''),
        coalesce(new.raw_user_meta_data ->> 'full_name', new.raw_user_meta_data ->> 'name'),
        new.raw_user_meta_data ->> 'avatar_url'
    )
    on conflict (id) do update
    set
        email = excluded.email,
        full_name = coalesce(excluded.full_name, public.profiles.full_name),
        avatar_url = coalesce(excluded.avatar_url, public.profiles.avatar_url);

    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row
    execute function public.handle_new_user();
