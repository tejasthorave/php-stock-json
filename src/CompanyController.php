<?php
class CompanyController
{
    private $ds;

    public function __construct(DataStore $ds)
    {
        $this->ds = $ds;
    }

    public function getCompany()
    {
        $data = $this->ds->read();
        if ($data === null) {
            http_response_code(500);
            echo json_encode(['error' => 'data file read error']);
            return;
        }
        echo json_encode($data['company']);
    }
}