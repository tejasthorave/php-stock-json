<?php
// ...existing code...
class StockController
{
    private $ds;
    private $numericFields = ['open','high','low','close','volume'];

    public function __construct(DataStore $ds)
    {
        $this->ds = $ds;
    }

    public function get(string $month)
    {
        $data = $this->ds->read();
        if ($data === null) { http_response_code(500); echo json_encode(['error'=>'data file read error']); return; }
        $stocks = $data['company']['stocks'];
        $idx = $this->ds->findStockIndex($stocks, $month);
        if ($idx === -1) { http_response_code(404); echo json_encode(['error'=>'not found']); return; }
        echo json_encode($stocks[$idx]);
    }

    public function update(string $month)
    {
        $data = $this->ds->read();
        if ($data === null) { http_response_code(500); echo json_encode(['error'=>'data file read error']); return; }
        $stocks = $data['company']['stocks'];
        $idx = $this->ds->findStockIndex($stocks, $month);
        if ($idx === -1) { http_response_code(404); echo json_encode(['error'=>'not found']); return; }
        $input = json_decode(file_get_contents('php://input'), true);
        if (!is_array($input)) { http_response_code(400); echo json_encode(['error'=>'invalid input']); return; }
        $updated = array_merge($stocks[$idx], $input);
        foreach ($this->numericFields as $f) {
            if (isset($updated[$f]) && $updated[$f] !== null) {
                $updated[$f] = is_numeric($updated[$f]) ? (strpos((string)$updated[$f], '.') !== false ? floatval($updated[$f]) : intval($updated[$f])) : $updated[$f];
            }
        }
        $data['company']['stocks'][$idx] = $updated;
        if (!$this->ds->write($data)) { http_response_code(500); echo json_encode(['error'=>'write failed']); return; }
        echo json_encode($updated);
    }

    public function delete(string $month)
    {
        $data = $this->ds->read();
        if ($data === null) { http_response_code(500); echo json_encode(['error'=>'data file read error']); return; }
        $stocks = $data['company']['stocks'];
        $idx = $this->ds->findStockIndex($stocks, $month);
        if ($idx === -1) { http_response_code(404); echo json_encode(['error'=>'not found']); return; }
        array_splice($data['company']['stocks'], $idx, 1);
        if (!$this->ds->write($data)) { http_response_code(500); echo json_encode(['error'=>'write failed']); return; }
        http_response_code(204);
    }
}