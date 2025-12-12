<?php
// StocksController.php

class StocksController
{
    private $ds;
    private $numericFields = ['open','high','low','close','volume'];

    public function __construct(DataStore $ds)
    {
        $this->ds = $ds;
    }

    public function list()
    {
        $data = $this->ds->read();
        if ($data === null) { http_response_code(500); echo json_encode(['error'=>'data file read error']); return; }
        echo json_encode($data['company']['stocks']);
    }

    public function create()
    {
        $input = json_decode(file_get_contents('php://input'), true);
        if (!is_array($input) || !isset($input['month'])) {
            http_response_code(400); echo json_encode(['error'=>'invalid input, require month']); return;
        }
        $data = $this->ds->read();
        if ($data === null) { http_response_code(500); echo json_encode(['error'=>'data file read error']); return; }
        $stocks = $data['company']['stocks'];
        if ($this->ds->findStockIndex($stocks, $input['month']) !== -1) {
            http_response_code(409); echo json_encode(['error'=>'month already exists']); return;
        }
        foreach ($this->numericFields as $f) {
            if (isset($input[$f]) && $input[$f] !== null) {
                $input[$f] = is_numeric($input[$f]) ? (strpos((string)$input[$f], '.') !== false ? floatval($input[$f]) : intval($input[$f])) : $input[$f];
            }
        }
        $data['company']['stocks'][] = $input;
        if (!$this->ds->write($data)) { http_response_code(500); echo json_encode(['error'=>'write failed']); return; }
        http_response_code(201);
        echo json_encode($input);
    }
}