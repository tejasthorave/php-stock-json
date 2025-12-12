<?php
// ...existing code...
class DataStore
{
    private $file;

    public function __construct(string $filePath)
    {
        $this->file = $filePath;
    }

    public function read(): ?array
    {
        if (!is_readable($this->file)) return null;
        $json = @file_get_contents($this->file);
        if ($json === false) return null;
        $data = json_decode($json, true);
        return is_array($data) ? $data : null;
    }

    public function write(array $data): bool
    {
        $json = json_encode($data, JSON_PRETTY_PRINT | JSON_UNESCAPED_SLASHES);
        if ($json === false) return false;
        // atomic write to temp file then rename
        $dir = dirname($this->file);
        $tmp = tempnam($dir, 'tmp_mrf_');
        if ($tmp === false) return false;
        $ok = file_put_contents($tmp, $json, LOCK_EX);
        if ($ok === false) { @unlink($tmp); return false; }
        return rename($tmp, $this->file);
    }

    public function findStockIndex(array $stocks, string $month): int
    {
        foreach ($stocks as $i => $s) {
            if (isset($s['month']) && $s['month'] === $month) return $i;
        }
        return -1;
    }
}