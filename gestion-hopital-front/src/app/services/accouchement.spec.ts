import { TestBed } from '@angular/core/testing';

import { Accouchement } from './accouchement';

describe('Accouchement', () => {
  let service: Accouchement;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(Accouchement);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
