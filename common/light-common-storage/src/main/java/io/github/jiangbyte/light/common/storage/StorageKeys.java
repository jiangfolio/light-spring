package io.github.jiangbyte.light.common.storage;

/** 存储相关 sys_config 键名（与 gozero / 初始化 SQL 对齐）。 */
public final class StorageKeys {

  public static final String PROVIDER = "storage.provider";
  public static final String ACCESS_MODE = "storage.access_mode";
  public static final String PUBLIC_BASE_URL = "storage.public_base_url";
  public static final String CHUNK_SIZE_BYTES = "storage.chunk_size_bytes";
  public static final String MAX_OBJECT_BYTES = "storage.max_object_bytes";
  public static final String UPLOAD_EXPIRE_SECONDS = "storage.upload_expire_seconds";
  public static final String FULL_CONTENT_HASH = "storage.integrity.full_content_hash";
  public static final String LOCAL_ROOT = "storage.local.root";
  public static final String ALLOWED_EXTENSIONS = "storage.allowed_extensions";

  public static final String DEFAULT_PROVIDER = "local";
  public static final String DEFAULT_ACCESS_MODE = "private";
  public static final String DEFAULT_LOCAL_ROOT = "./data/storage";
  public static final String DEFAULT_ALLOWED_EXTENSIONS =
      "jpg,jpeg,png,gif,webp,bmp,pdf,txt,csv,doc,docx,xls,xlsx,ppt,pptx,zip,7z,mp3,mp4";

  private StorageKeys() {}
}
