from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    database_path: str = "./data/claims.db"

    model_config = SettingsConfigDict(
        env_prefix="CLAIMS_",
        env_file=".env",
        extra="ignore",
    )


settings = Settings()

